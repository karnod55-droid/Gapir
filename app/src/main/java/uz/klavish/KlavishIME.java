package uz.klavish;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KlavishIME extends InputMethodService {
    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private static final int OFF = 0, ONE = 1, LOCK = 2;
    private static final int K_LETTER = 0, K_SPECIAL = 1, K_ACCENT = 2, K_PILL = 3;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<KeyView> letterKeys = new ArrayList<>();
    private Theme theme = Theme.ALL[0];
    private int lang;
    private int page;           // 0 harflar, 1 belgilar, 2 qo'shimcha belgilar
    private int shift = OFF;
    private long lastShiftTap;
    private String sig = "";
    private EditorInfo editor;
    private Dictation dictation;

    private LinearLayout root;
    private FrameLayout content;
    private TextView status;
    private FrameLayout micBtn;
    private ImageView micIcon;
    private KeyView shiftKey;

    // ---------------------------------------------------------------- hayot sikli

    @Override
    public void onCreate() {
        super.onCreate();
        dictation = new Dictation(this, main, new Dictation.Listener() {
            @Override public void onState(int state) { updateMic(state); }

            @Override public void onText(String text) { insertDictated(text); }

            @Override public void onError(String message) { toast(message); }
        });
    }

    @Override
    public boolean onEvaluateFullscreenMode() { return false; }

    @Override
    public View onCreateInputView() {
        loadPrefs();
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        content = new FrameLayout(this);
        rebuildAll();
        return root;
    }

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        editor = info;
        if (root == null) return;
        String old = sig;
        loadPrefs();
        if (!sig.equals(old)) rebuildAll();
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        page = (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) ? 1 : 0;
        shift = capsWanted() ? ONE : OFF;
        showKeyboard();
    }

    @Override
    public void onFinishInputView(boolean finishingInput) {
        if (dictation.state() == Dictation.LISTENING) dictation.cancel();
        super.onFinishInputView(finishingInput);
    }

    @Override
    public void onDestroy() {
        dictation.release();
        super.onDestroy();
    }

    private void loadPrefs() {
        theme = Theme.ALL[Math.min(Prefs.theme(this), Theme.ALL.length - 1)];
        lang = Prefs.lang(this);
        if (lang < 0 || lang >= Prefs.LANG_IDS.length || !Prefs.langOn(this, lang)) {
            for (int i = 0; i < Prefs.LANG_IDS.length; i++) {
                if (Prefs.langOn(this, i)) {
                    lang = i;
                    break;
                }
            }
        }
        sig = Prefs.theme(this) + ":" + Prefs.langMask(this);
    }

    // ---------------------------------------------------------------- yordamchilar

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private int rowH() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE ? 40 : 50;
    }

    private int panelH() { return dp(5 * rowH() + 10); }

    private boolean touchExploration() {
        AccessibilityManager am = getSystemService(AccessibilityManager.class);
        return am != null && am.isTouchExplorationEnabled();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    private void buzz(View v) {
        if (Prefs.haptic(this)) v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private GradientDrawable shape(int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radiusDp));
        return g;
    }

    private StateListDrawable keyBg(int color, float radiusDp) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, shape(theme.pressed(color), radiusDp));
        s.addState(new int[]{}, shape(color, radiusDp));
        return s;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private StateListDrawable ovalBg(int normal, int pressed) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, oval(pressed));
        s.addState(new int[]{}, oval(normal));
        return s;
    }

    // ---------------------------------------------------------------- tugma

    static final class KeyView extends FrameLayout {
        final TextView tv;
        final ImageView iv;
        private TextView hint;

        KeyView(android.content.Context c) {
            super(c);
            tv = new TextView(c);
            tv.setGravity(Gravity.CENTER);
            tv.setIncludeFontPadding(false);
            tv.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(tv, new FrameLayout.LayoutParams(MATCH, MATCH));
            iv = new ImageView(c);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            int p = (int) (11 * c.getResources().getDisplayMetrics().density);
            iv.setPadding(p, p, p, p);
            iv.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(iv, new FrameLayout.LayoutParams(MATCH, MATCH));
        }

        void setHint(String s, int color) {
            if (hint == null) {
                hint = new TextView(getContext());
                hint.setTextSize(11);
                hint.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.TOP | Gravity.END);
                int m = (int) (4 * getResources().getDisplayMetrics().density);
                lp.setMargins(0, m, m, 0);
                addView(hint, lp);
            }
            hint.setText(s);
            hint.setTextColor(color);
        }
    }

    private LinearLayout.LayoutParams keyLp(float weight) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, MATCH, weight);
        lp.setMargins(dp(2.5f), dp(2.5f), dp(2.5f), dp(2.5f));
        return lp;
    }

    private KeyView mk(String label, int icon, float weight, int kind) {
        KeyView k = new KeyView(this);
        boolean pill = kind == K_ACCENT || kind == K_PILL;
        int color = kind == K_ACCENT ? theme.accent : (kind == K_LETTER ? theme.key : theme.special);
        k.setBackground(keyBg(color, pill ? 24 : 8));
        int fg = kind == K_ACCENT ? theme.accentOn : theme.text;
        if (icon != 0) {
            k.iv.setImageResource(icon);
            k.iv.setColorFilter(fg);
            k.tv.setVisibility(View.GONE);
        } else {
            k.iv.setVisibility(View.GONE);
            k.tv.setText(label);
            k.tv.setTextColor(fg);
            k.tv.setTextSize(Layouts.ROWS[lang][0].split(" ").length > 10 ? 19 : 22);
            k.setContentDescription(label);
        }
        k.setLayoutParams(keyLp(weight));
        return k;
    }

    private void bind(KeyView k, Runnable tap, Runnable longTap, String[] alts, boolean letters, boolean repeat) {
        k.setOnClickListener(v -> tap.run());
        k.setOnTouchListener(new KeyTouch(tap, longTap, alts, letters, repeat));
    }

    private final class KeyTouch implements View.OnTouchListener {
        final Runnable tap, longTap;
        final String[] alts;
        final boolean letters, repeat;
        boolean fired;
        int sel;
        int popupLeft;
        final int itemW = dp(44);
        PopupWindow popup;
        TextView[] items;
        View keyView;
        final Runnable lp = this::onLong;
        final Runnable rep = new Runnable() {
            @Override public void run() {
                tap.run();
                main.postDelayed(this, 45);
            }
        };

        KeyTouch(Runnable tap, Runnable longTap, String[] alts, boolean letters, boolean repeat) {
            this.tap = tap;
            this.longTap = longTap;
            this.alts = alts;
            this.letters = letters;
            this.repeat = repeat;
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            if (touchExploration()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    keyView = v;
                    fired = false;
                    v.setPressed(true);
                    buzz(v);
                    if (repeat) {
                        tap.run();
                        fired = true;
                        main.postDelayed(rep, 380);
                    } else if (alts != null || longTap != null) {
                        main.postDelayed(lp, 380);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (popup != null) select(e.getRawX());
                    return true;
                case MotionEvent.ACTION_UP:
                    finish(true);
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    finish(false);
                    return true;
                default:
                    return true;
            }
        }

        void finish(boolean up) {
            main.removeCallbacks(lp);
            main.removeCallbacks(rep);
            if (keyView != null) keyView.setPressed(false);
            if (popup != null) {
                popup.dismiss();
                popup = null;
                if (up) {
                    String s = alts[Math.max(sel, 0)];
                    if (letters) typeLetter(s); else typeText(s);
                }
            } else if (up && !fired) {
                tap.run();
            }
        }

        void onLong() {
            fired = true;
            if (alts != null) showPopup(); else if (longTap != null) longTap.run();
        }

        void showPopup() {
            LinearLayout box = new LinearLayout(KlavishIME.this);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setBackground(shape(theme.special, 10));
            box.setPadding(dp(4), dp(4), dp(4), dp(4));
            items = new TextView[alts.length];
            for (int i = 0; i < alts.length; i++) {
                TextView t = new TextView(KlavishIME.this);
                t.setText(letters && shift != OFF ? alts[i].toUpperCase(Locale.ROOT) : alts[i]);
                t.setTextSize(22);
                t.setGravity(Gravity.CENTER);
                t.setLayoutParams(new LinearLayout.LayoutParams(itemW, dp(48)));
                items[i] = t;
                box.addView(t);
            }
            sel = 0;
            highlight();
            box.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int w = box.getMeasuredWidth();
            int h = box.getMeasuredHeight();
            int[] loc = new int[2];
            keyView.getLocationOnScreen(loc);
            int screen = getResources().getDisplayMetrics().widthPixels;
            int x = Math.max(0, Math.min(screen - w, loc[0] + keyView.getWidth() / 2 - w / 2));
            int y = loc[1] - h - dp(6);
            popupLeft = x + dp(4);
            popup = new PopupWindow(box, WRAP, WRAP);
            popup.setTouchable(false);
            popup.setClippingEnabled(false);
            popup.showAtLocation(keyView, Gravity.NO_GRAVITY, x, y);
        }

        void select(float rawX) {
            int i = (int) ((rawX - popupLeft) / itemW);
            i = Math.max(0, Math.min(alts.length - 1, i));
            if (i != sel) {
                sel = i;
                highlight();
            }
        }

        void highlight() {
            for (int i = 0; i < items.length; i++) {
                boolean on = i == sel;
                items[i].setBackground(on ? shape(theme.accent, 8) : null);
                items[i].setTextColor(on ? theme.accentOn : theme.text);
            }
        }
    }

    // ---------------------------------------------------------------- yig'ish

    private void rebuildAll() {
        root.setBackgroundColor(theme.bg);
        root.removeAllViews();
        content.removeAllViews();
        root.addView(buildToolbar(), new LinearLayout.LayoutParams(MATCH, dp(44)));
        root.addView(content, new LinearLayout.LayoutParams(MATCH, WRAP));
        showKeyboard();
    }

    private void showKeyboard() {
        content.removeAllViews();
        content.addView(buildKeyboard());
        refreshShift();
    }

    private ImageView toolIcon(int res, String desc, View.OnClickListener l) {
        ImageView v = new ImageView(this);
        v.setImageResource(res);
        v.setColorFilter(theme.text);
        v.setPadding(dp(10), dp(10), dp(10), dp(10));
        v.setContentDescription(desc);
        v.setOnClickListener(l);
        v.setBackground(ovalBg(Color.TRANSPARENT, theme.special));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
        return v;
    }

    private View buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(6), 0, dp(8), 0);
        bar.addView(toolIcon(R.drawable.ic_emoji, "Emoji", v -> showEmoji()));
        bar.addView(toolIcon(R.drawable.ic_paste, "Qo'yish", v -> paste()));
        bar.addView(toolIcon(R.drawable.ic_palette, "Mavzu", v -> showThemes()));
        bar.addView(toolIcon(R.drawable.ic_settings, "Sozlamalar", v -> openSettings()));

        status = new TextView(this);
        status.setTextColor(theme.text);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setSingleLine(true);
        status.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1f));
        bar.addView(status);

        micBtn = new FrameLayout(this);
        micIcon = new ImageView(this);
        micIcon.setImageResource(R.drawable.ic_mic);
        micIcon.setPadding(dp(8), dp(8), dp(8), dp(8));
        micIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        micBtn.addView(micIcon, new FrameLayout.LayoutParams(MATCH, MATCH));
        micBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        micBtn.setOnClickListener(v -> toggleDictation());
        micBtn.setOnTouchListener(new MicTouch());
        bar.addView(micBtn);
        updateMic(dictation.state());
        return bar;
    }

    private View buildKeyboard() {
        letterKeys.clear();
        shiftKey = null;
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(3), dp(4), dp(3), dp(6));
        col.setLayoutParams(new FrameLayout.LayoutParams(MATCH, panelH()));

        LinearLayout nums = row();
        for (String d : "1 2 3 4 5 6 7 8 9 0".split(" ")) {
            KeyView k = textKey(d, 1f);
            k.tv.setTextSize(20);
            nums.addView(k);
        }
        col.addView(nums);

        if (page == 0) {
            String[] r1 = Layouts.ROWS[lang][0].split(" ");
            String[] r2 = Layouts.ROWS[lang][1].split(" ");
            String[] r3 = Layouts.ROWS[lang][2].split(" ");
            int w = r1.length;
            LinearLayout a = row();
            for (String s : r1) a.addView(letterKey(s));
            col.addView(a);

            LinearLayout b = row();
            float pad = (w - r2.length) / 2f;
            if (pad > 0) b.addView(spacer(pad));
            for (String s : r2) b.addView(letterKey(s));
            if (pad > 0) b.addView(spacer(pad));
            col.addView(b);

            LinearLayout c = row();
            float side = (w - r3.length) / 2f;
            shiftKey = mk(null, R.drawable.ic_shift, side, K_SPECIAL);
            shiftKey.setContentDescription("Katta harf");
            bind(shiftKey, this::onShift, null, null, false, false);
            c.addView(shiftKey);
            for (String s : r3) c.addView(letterKey(s));
            c.addView(backKey(side));
            col.addView(c);
        } else {
            String[] sym = page == 1 ? Layouts.SYM1 : Layouts.SYM2;
            String[] r1 = sym[0].split(" ");
            String[] r2 = sym[1].split(" ");
            String[] r3 = sym[2].split(" ");
            LinearLayout a = row();
            for (String s : r1) a.addView(textKey(s, 1f));
            col.addView(a);

            LinearLayout b = row();
            float pad = (10 - r2.length) / 2f;
            b.addView(spacer(pad));
            for (String s : r2) b.addView(textKey(s, 1f));
            b.addView(spacer(pad));
            col.addView(b);

            LinearLayout c = row();
            float side = (10 - r3.length) / 2f;
            KeyView more = mk(page == 1 ? "=\\<" : "?123", 0, side, K_PILL);
            more.tv.setTextSize(15);
            bind(more, () -> {
                page = page == 1 ? 2 : 1;
                showKeyboard();
            }, null, null, false, false);
            c.addView(more);
            for (String s : r3) c.addView(textKey(s, 1f));
            c.addView(backKey(side));
            col.addView(c);
        }
        col.addView(bottomRow());
        return col;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutParams(new LinearLayout.LayoutParams(MATCH, 0, 1f));
        return r;
    }

    private View spacer(float weight) {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, 1, weight));
        return v;
    }

    private KeyView letterKey(String s) {
        KeyView k = mk(s, 0, 1f, K_LETTER);
        k.setTag(s);
        bind(k, () -> typeLetter(s), null, Layouts.alts(lang, s), true, false);
        letterKeys.add(k);
        return k;
    }

    private KeyView textKey(String s, float weight) {
        KeyView k = mk(s, 0, weight, K_LETTER);
        bind(k, () -> typeText(s), null, null, false, false);
        return k;
    }

    private KeyView backKey(float weight) {
        KeyView k = mk(null, R.drawable.ic_backspace, weight, K_SPECIAL);
        k.setContentDescription("O'chirish");
        bind(k, this::del, null, null, false, true);
        return k;
    }

    private View bottomRow() {
        LinearLayout r = row();
        KeyView sym = mk(page == 0 ? "?123" : "ABC", 0, 1.5f, K_PILL);
        sym.tv.setTextSize(15);
        bind(sym, () -> {
            page = page == 0 ? 1 : 0;
            showKeyboard();
        }, null, null, false, false);
        r.addView(sym);

        KeyView comma = mk(",", 0, 1f, K_LETTER);
        comma.setHint("\u263A", theme.text);
        bind(comma, () -> typeText(","), this::showEmoji, null, false, false);
        r.addView(comma);

        KeyView globe = mk(null, R.drawable.ic_globe, 1f, K_SPECIAL);
        globe.setContentDescription("Tilni almashtirish");
        bind(globe, this::nextLang, this::pickIme, null, false, false);
        r.addView(globe);

        KeyView space = mk(Prefs.LANG_NAMES[lang], 0, 4f, K_LETTER);
        space.tv.setTextSize(14);
        space.tv.setAlpha(0.7f);
        space.setContentDescription("Probel, " + Prefs.LANG_NAMES[lang]);
        bind(space, () -> typeText(" "), this::pickIme, null, false, false);
        r.addView(space);

        KeyView dot = mk(".", 0, 1f, K_LETTER);
        bind(dot, () -> typeText("."), null, Layouts.punct(lang), false, false);
        r.addView(dot);

        KeyView enter = mk(null, R.drawable.ic_enter, 1.5f, K_ACCENT);
        enter.setContentDescription("Enter");
        bind(enter, this::enter, null, null, false, false);
        r.addView(enter);
        return r;
    }

    // ---------------------------------------------------------------- matn kiritish

    private boolean capsWanted() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null || editor == null || editor.inputType == InputType.TYPE_NULL) return false;
        return ic.getCursorCapsMode(editor.inputType) != 0;
    }

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.commitText(s, 1);
        afterCommit();
    }

    private void afterCommit() {
        if (shift == LOCK || page != 0) return;
        int want = capsWanted() ? ONE : OFF;
        if (want != shift) {
            shift = want;
            refreshShift();
        }
    }

    private void typeLetter(String s) { commit(shift != OFF ? s.toUpperCase(Locale.ROOT) : s); }

    private void typeText(String s) { commit(s); }

    private void del() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence sel = ic.getSelectedText(0);
        if (sel != null && sel.length() > 0) ic.commitText("", 1);
        else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
        afterCommit();
    }

    private void enter() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        int a = editor == null ? EditorInfo.IME_ACTION_NONE : (editor.imeOptions & EditorInfo.IME_MASK_ACTION);
        boolean plain = editor == null
                || (editor.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
                || a == EditorInfo.IME_ACTION_NONE || a == EditorInfo.IME_ACTION_UNSPECIFIED;
        if (plain) sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER);
        else ic.performEditorAction(a);
        afterCommit();
    }

    private void paste() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.performContextMenuAction(android.R.id.paste);
    }

    private void onShift() {
        long now = SystemClock.uptimeMillis();
        if (shift == LOCK) shift = OFF;
        else if (shift == ONE && now - lastShiftTap < 400) shift = LOCK;
        else shift = shift == OFF ? ONE : OFF;
        lastShiftTap = now;
        refreshShift();
    }

    private void refreshShift() {
        for (KeyView k : letterKeys) {
            String s = (String) k.getTag();
            String t = shift != OFF ? s.toUpperCase(Locale.ROOT) : s;
            k.tv.setText(t);
            k.setContentDescription(t);
        }
        if (shiftKey != null) {
            shiftKey.iv.setImageResource(shift == OFF ? R.drawable.ic_shift
                    : (shift == ONE ? R.drawable.ic_shift_on : R.drawable.ic_shift_lock));
            shiftKey.iv.setColorFilter(shift == OFF ? theme.text : theme.accent);
        }
    }

    private void nextLang() {
        for (int i = 1; i < Prefs.LANG_IDS.length; i++) {
            int idx = (lang + i) % Prefs.LANG_IDS.length;
            if (Prefs.langOn(this, idx)) {
                lang = idx;
                Prefs.setLang(this, lang);
                showKeyboard();
                return;
            }
        }
        pickIme();
    }

    private void pickIme() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm != null) imm.showInputMethodPicker();
    }

    private void openSettings() {
        Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i);
        requestHideSelf(0);
    }

    // ---------------------------------------------------------------- mikrofon

    private final class MicTouch implements View.OnTouchListener {
        long down;
        boolean ignore;

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            if (touchExploration()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    down = SystemClock.uptimeMillis();
                    buzz(v);
                    int st = dictation.state();
                    if (st == Dictation.LISTENING) {
                        dictation.stop();
                        ignore = true;
                    } else if (st == Dictation.IDLE) {
                        ignore = !startDictation();
                    } else {
                        ignore = true;
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    // Uzoq ushlab turilsa: qo'yib yuborilganda to'xtaydi. Qisqa bosilsa: yana bosguncha davom etadi.
                    if (!ignore && SystemClock.uptimeMillis() - down > 600
                            && dictation.state() == Dictation.LISTENING) {
                        dictation.stop();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    private void toggleDictation() {
        int st = dictation.state();
        if (st == Dictation.LISTENING) dictation.stop();
        else if (st == Dictation.IDLE) startDictation();
    }

    private boolean startDictation() {
        String code = Layouts.ASR[lang];
        if (code == null) {
            toast("Rus tilida ovozli yozish hozircha yo'q. O'zbekcha yoki inglizcha klaviaturani tanlang.");
            return false;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toast("Mikrofonga ruxsat bering");
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            requestHideSelf(0);
            return false;
        }
        dictation.start(code);
        return dictation.state() == Dictation.LISTENING;
    }

    private void updateMic(int state) {
        if (micBtn == null || status == null) return;
        int bg = state == Dictation.LISTENING ? 0xFFD93025
                : (state == Dictation.WORKING ? theme.accent : theme.special);
        int fg = state == Dictation.LISTENING ? Color.WHITE
                : (state == Dictation.WORKING ? theme.accentOn : theme.text);
        micBtn.setBackground(ovalBg(bg, Theme.mix(bg, Color.WHITE, 0.2f)));
        micIcon.setColorFilter(fg);
        micBtn.setContentDescription(state == Dictation.LISTENING ? "To'xtatish" : "Ovozli yozish");
        status.setText(state == Dictation.LISTENING ? "Eshitilmoqda\u2026"
                : (state == Dictation.WORKING ? "Yozilmoqda\u2026" : ""));
    }

    private void insertDictated(String t) {
        if (t == null || t.isEmpty()) {
            toast("Ovoz eshitilmadi");
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence before = ic.getTextBeforeCursor(1, 0);
        boolean space = before != null && before.length() == 1 && !Character.isWhitespace(before.charAt(0));
        ic.commitText(space ? " " + t : t, 1);
        afterCommit();
    }

    // ---------------------------------------------------------------- emoji va mavzu panellari

    private LinearLayout panel() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(3), dp(4), dp(3), dp(6));
        col.setLayoutParams(new FrameLayout.LayoutParams(MATCH, panelH()));
        return col;
    }

    private View bottomBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(46)));
        KeyView abc = mk("ABC", 0, 1f, K_PILL);
        abc.tv.setTextSize(15);
        abc.setLayoutParams(wideLp());
        bind(abc, this::showKeyboard, null, null, false, false);
        bar.addView(abc);
        bar.addView(spacer(1f));
        KeyView back = mk(null, R.drawable.ic_backspace, 1f, K_SPECIAL);
        back.setContentDescription("O'chirish");
        back.setLayoutParams(wideLp());
        bind(back, this::del, null, null, false, true);
        bar.addView(back);
        return bar;
    }

    private LinearLayout.LayoutParams wideLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(84), MATCH);
        lp.setMargins(dp(2.5f), dp(2.5f), dp(2.5f), dp(2.5f));
        return lp;
    }

    private void showEmoji() { showEmoji(0); }

    private void showEmoji(int cat) {
        LinearLayout col = panel();
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(40)));
        for (int i = 0; i < Emoji.TABS.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(Emoji.TABS[i]);
            t.setTextSize(20);
            t.setGravity(Gravity.CENTER);
            t.setContentDescription("Emoji bo'limi " + (i + 1));
            if (i == cat) t.setBackground(shape(theme.key, 10));
            t.setLayoutParams(new LinearLayout.LayoutParams(0, MATCH, 1f));
            t.setOnClickListener(v -> showEmoji(idx));
            tabs.addView(t);
        }
        col.addView(tabs);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        String[] items = Emoji.CATS[cat];
        for (int i = 0; i < items.length; i += 8) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < 8; j++) {
                TextView t = new TextView(this);
                t.setGravity(Gravity.CENTER);
                t.setTextSize(26);
                t.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));
                if (i + j < items.length) {
                    final String e = items[i + j];
                    t.setText(e);
                    t.setContentDescription(e);
                    t.setOnClickListener(v -> {
                        buzz(v);
                        commit(e);
                    });
                }
                r.addView(t);
            }
            list.addView(r);
        }
        sv.addView(list);
        col.addView(sv, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        col.addView(bottomBar());
        content.removeAllViews();
        content.addView(col);
    }

    private void showThemes() {
        LinearLayout col = panel();
        TextView title = new TextView(this);
        title.setText("Mavzu tanlang");
        title.setTextColor(theme.text);
        title.setTextSize(16);
        title.setGravity(Gravity.CENTER);
        title.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(32)));
        col.addView(title);

        int per = 4;
        for (int start = 0; start < Theme.ALL.length; start += per) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            r.setLayoutParams(new LinearLayout.LayoutParams(MATCH, 0, 1f));
            for (int j = 0; j < per; j++) {
                int idx = start + j;
                if (idx >= Theme.ALL.length) {
                    r.addView(spacer(1f));
                    continue;
                }
                r.addView(themeCell(idx));
            }
            col.addView(r);
        }
        col.addView(bottomBar());
        content.removeAllViews();
        content.addView(col);
    }

    private View themeCell(final int idx) {
        final Theme t = Theme.ALL[idx];
        boolean current = t == theme;
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER);
        cell.setLayoutParams(new LinearLayout.LayoutParams(0, MATCH, 1f));

        LinearLayout preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.HORIZONTAL);
        preview.setGravity(Gravity.CENTER);
        GradientDrawable bg = shape(t.bg, 10);
        bg.setStroke(dp(2), current ? theme.accent : Theme.mix(t.bg, t.text, 0.3f));
        preview.setBackground(bg);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(70), dp(42));
        plp.setMargins(0, dp(2), 0, dp(2));
        preview.setLayoutParams(plp);
        int[] colors = {t.key, t.key, t.accent};
        for (int c : colors) {
            View k = new View(this);
            k.setBackground(shape(c, 4));
            LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(dp(16), dp(18));
            klp.setMargins(dp(2), 0, dp(2), 0);
            preview.addView(k, klp);
        }
        cell.addView(preview);

        TextView label = new TextView(this);
        label.setText(t.name);
        label.setTextColor(theme.text);
        label.setTextSize(13);
        label.setGravity(Gravity.CENTER);
        cell.addView(label);

        cell.setContentDescription("Mavzu: " + t.name);
        cell.setOnClickListener(v -> {
            Prefs.setTheme(this, idx);
            loadPrefs();
            rebuildAll();
        });
        return cell;
    }
}
