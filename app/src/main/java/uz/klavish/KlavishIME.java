package uz.klavish;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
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
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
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
    // sahifalar: 0 harflar, 1 belgilar, 2 qo'shimcha belgilar, 3 raqamlar
    private static final int P_LETTERS = 0, P_SYM1 = 1, P_SYM2 = 2, P_NUM = 3;

    private final Handler main = new Handler(Looper.getMainLooper());
    private final List<KeyView> letterKeys = new ArrayList<>();
    private Theme theme = Theme.ALL[0];
    private int lang;
    private int page;
    private int shift = OFF;
    private long lastShiftTap;
    private long lastSpace;
    private String sig = "";
    private EditorInfo editor;
    private Dictation dictation;
    private ClickSound click;
    private ClipboardManager clipboard;

    // sozlamalar
    private float keyScale = 1.15f;
    private float heightScale = 1f;
    private boolean numRow = true, preview = true, autoCap = true, dblSpace = true, spaceSwipe = true;
    private boolean micOn = true, spaceBefore = true, vibOn = true, soundOn = false;
    private int vibStr = 5, soundVol = 50, longDelay = 350;

    private LinearLayout root;
    private FrameLayout content;
    private TextView status;
    private FrameLayout micBtn;
    private ImageView micIcon;
    private KeyView shiftKey;

    private final ClipboardManager.OnPrimaryClipChangedListener clipListener = this::captureClip;

    // ---------------------------------------------------------------- hayot sikli

    @Override
    public void onCreate() {
        super.onCreate();
        dictation = new Dictation(this, main, new Dictation.Listener() {
            @Override public void onState(int state) { updateMic(state); }

            @Override public void onText(String text) { insertDictated(text); }

            @Override public void onError(String message) { toast(message); }
        });
        clipboard = getSystemService(ClipboardManager.class);
        if (clipboard != null) clipboard.addPrimaryClipChangedListener(clipListener);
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
        captureClip();
        if (root == null) return;
        String old = sig;
        loadPrefs();
        if (!sig.equals(old)) rebuildAll();
        int cls = info.inputType & InputType.TYPE_MASK_CLASS;
        page = (cls == InputType.TYPE_CLASS_NUMBER || cls == InputType.TYPE_CLASS_PHONE) ? P_NUM : P_LETTERS;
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
        if (clipboard != null) clipboard.removePrimaryClipChangedListener(clipListener);
        if (click != null) click.release();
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
        keyScale = Prefs.keySize(this) / 100f;
        heightScale = Prefs.height(this) / 100f;
        numRow = Prefs.numRow(this);
        preview = Prefs.preview(this);
        autoCap = Prefs.autoCap(this);
        dblSpace = Prefs.dblSpace(this);
        spaceSwipe = Prefs.spaceSwipe(this);
        micOn = Prefs.mic(this);
        spaceBefore = Prefs.spaceBefore(this);
        vibOn = Prefs.vib(this);
        vibStr = Prefs.vibStrength(this);
        soundOn = Prefs.sound(this);
        soundVol = Prefs.soundVol(this);
        longDelay = Prefs.longDelay(this);
        if (soundOn && click == null) click = new ClickSound();
        sig = Prefs.signature(this);
    }

    // ---------------------------------------------------------------- yordamchilar

    private String str(String key) { return S.g(this, key); }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private float rowH() {
        boolean land = getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        return (land ? 42f : 56f) * heightScale;
    }

    private int panelH() { return dp((numRow ? 5 : 4) * rowH() + 10); }

    private boolean touchExploration() {
        AccessibilityManager am = getSystemService(AccessibilityManager.class);
        return am != null && am.isTouchExplorationEnabled();
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    /** Tebranish va tovush. */
    private void feedback() {
        if (vibOn) {
            try {
                Vibrator v = getSystemService(Vibrator.class);
                if (v != null && v.hasVibrator()) {
                    int ms = 6 + vibStr * 3;
                    int amp = v.hasAmplitudeControl() ? Math.min(255, 40 + vibStr * 22)
                            : VibrationEffect.DEFAULT_AMPLITUDE;
                    v.vibrate(VibrationEffect.createOneShot(ms, amp));
                }
            } catch (Exception ignored) { }
        }
        if (soundOn && click != null) click.play(soundVol / 100f);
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
            int p = (int) (5 * c.getResources().getDisplayMetrics().density);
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

    private float letterSp() {
        return (Layouts.ROWS[lang][0].split(" ").length > 10 ? 21f : 25f) * keyScale;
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
            k.tv.setTextSize(letterSp());
            k.setContentDescription(label);
        }
        k.setLayoutParams(keyLp(weight));
        return k;
    }

    private void bind(KeyView k, Runnable tap, Runnable longTap, String[] alts, boolean letters, boolean repeat) {
        bind(k, tap, longTap, alts, letters, repeat, false, false);
    }

    private void bind(KeyView k, Runnable tap, Runnable longTap, String[] alts, boolean letters,
                      boolean repeat, boolean previewable, boolean swipe) {
        k.setOnClickListener(v -> {
            if (recentAct(v)) return; // TalkBack qo'yib yuborishda allaqachon yozgan bo'lsa, ikki marta yozmaymiz
            markAct(v);
            tap.run();
        });
        KeyTouch kt = new KeyTouch(tap, longTap, alts, letters, repeat, previewable, swipe);
        k.setOnTouchListener(kt);
        k.setOnHoverListener(kt);
    }

    // TalkBack: barmoq ustida yurganda tugma o'qiladi va kattalashadi, qo'yib yuborilganda yoziladi.
    private View lastActView;
    private long lastActTime;
    private Runnable hoverPending;

    private boolean recentAct(View v) {
        return touchExploration() && v == lastActView && SystemClock.uptimeMillis() - lastActTime < 350;
    }

    private void markAct(View v) {
        lastActView = v;
        lastActTime = SystemClock.uptimeMillis();
    }

    private final class KeyTouch implements View.OnTouchListener, View.OnHoverListener {
        final Runnable tap, longTap;
        final String[] alts;
        final boolean letters, repeat, previewable, swipe;
        boolean fired;
        int sel;
        int popupLeft;
        float lastStepX;
        final int itemW = dp(46);
        PopupWindow popup, pv;
        TextView[] items;
        View keyView;
        final Runnable lp = this::onLong;
        final Runnable rep = new Runnable() {
            @Override public void run() {
                tap.run();
                feedback();
                main.postDelayed(this, 45);
            }
        };

        KeyTouch(Runnable tap, Runnable longTap, String[] alts, boolean letters, boolean repeat,
                 boolean previewable, boolean swipe) {
            this.tap = tap;
            this.longTap = longTap;
            this.alts = alts;
            this.letters = letters;
            this.repeat = repeat;
            this.previewable = previewable;
            this.swipe = swipe;
        }

        @Override
        public boolean onHover(View v, MotionEvent e) {
            if (!touchExploration()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_HOVER_ENTER:
                    if (hoverPending != null) {
                        main.removeCallbacks(hoverPending);
                        hoverPending = null;
                    }
                    keyView = v;
                    hidePreview();
                    showPreview();
                    break;
                case MotionEvent.ACTION_HOVER_EXIT:
                    hidePreview();
                    // boshqa tugmaga o'tilsa HOVER_ENTER shu zahoti keladi va bu bekor bo'ladi;
                    // aks holda barmoq ko'tarilgan: tugma yoziladi
                    final View key = v;
                    hoverPending = () -> {
                        hoverPending = null;
                        if (recentAct(key)) return;
                        markAct(key);
                        feedback();
                        tap.run();
                    };
                    main.post(hoverPending);
                    break;
                default:
                    break;
            }
            return false; // TalkBack tugmani o'zi o'qib beradi
        }

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    keyView = v;
                    fired = false;
                    lastStepX = e.getRawX();
                    v.setPressed(true);
                    feedback();
                    if (repeat) {
                        tap.run();
                        fired = true;
                        main.postDelayed(rep, 380);
                    } else {
                        showPreview();
                        if (alts != null || longTap != null) main.postDelayed(lp, longDelay);
                    }
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (popup != null) {
                        select(e.getRawX());
                    } else if (swipe && spaceSwipe) {
                        int step = dp(14);
                        float dx = e.getRawX() - lastStepX;
                        while (Math.abs(dx) >= step) {
                            moveCursor(dx > 0 ? 1 : -1);
                            lastStepX += dx > 0 ? step : -step;
                            dx = e.getRawX() - lastStepX;
                            fired = true;
                            main.removeCallbacks(lp);
                        }
                    }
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
            hidePreview();
            if (keyView != null) keyView.setPressed(false);
            if (popup != null) {
                popup.dismiss();
                popup = null;
                if (up) {
                    String s = alts[Math.max(sel, 0)];
                    if (letters) typeLetter(s); else typeText(s);
                }
            } else if (up && !fired) {
                if (!recentAct(keyView)) {
                    markAct(keyView);
                    tap.run();
                }
            }
        }

        void onLong() {
            fired = true;
            hidePreview();
            if (alts != null) showPopup(); else if (longTap != null) longTap.run();
        }

        void showPreview() {
            if (!preview || !previewable || !(keyView instanceof KeyView)) return;
            CharSequence t = ((KeyView) keyView).tv.getText();
            if (t == null || t.length() == 0 || t.length() > 2) return;
            TextView tv = new TextView(KlavishIME.this);
            tv.setText(t);
            tv.setTextSize(34);
            tv.setTextColor(theme.text);
            tv.setGravity(Gravity.CENTER);
            tv.setBackground(shape(theme.pressed(theme.key), 12));
            tv.setMinWidth(dp(56));
            tv.setPadding(dp(10), dp(4), dp(10), dp(4));
            tv.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            int w = tv.getMeasuredWidth();
            int h = tv.getMeasuredHeight();
            int[] loc = new int[2];
            keyView.getLocationOnScreen(loc);
            int screen = getResources().getDisplayMetrics().widthPixels;
            int x = Math.max(0, Math.min(screen - w, loc[0] + keyView.getWidth() / 2 - w / 2));
            int y = loc[1] - h - dp(4);
            try {
                pv = new PopupWindow(tv, w, h);
                pv.setTouchable(false);
                pv.setClippingEnabled(false);
                pv.showAtLocation(keyView, Gravity.NO_GRAVITY, x, y);
            } catch (Exception ex) {
                pv = null;
            }
        }

        void hidePreview() {
            if (pv != null) {
                try {
                    pv.dismiss();
                } catch (Exception ignored) { }
                pv = null;
            }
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
                t.setTextSize(24);
                t.setGravity(Gravity.CENTER);
                t.setLayoutParams(new LinearLayout.LayoutParams(itemW, dp(52)));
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
            try {
                popup = new PopupWindow(box, WRAP, WRAP);
                popup.setTouchable(false);
                popup.setClippingEnabled(false);
                popup.showAtLocation(keyView, Gravity.NO_GRAVITY, x, y);
            } catch (Exception ex) {
                popup = null;
            }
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
        root.addView(buildToolbar(), new LinearLayout.LayoutParams(MATCH, dp(46)));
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
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        return v;
    }

    private View buildToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(6), 0, dp(8), 0);
        bar.addView(toolIcon(R.drawable.ic_emoji, str("emoji"), v -> showEmoji()));
        bar.addView(toolIcon(R.drawable.ic_paste, str("clipboard"), v -> showClipboard()));
        bar.addView(toolIcon(R.drawable.ic_palette, str("theme"), v -> showThemes()));
        bar.addView(toolIcon(R.drawable.ic_settings, str("settings"), v -> openSettings()));
        final TextView sh = new TextView(this);
        sh.setText("Sh");
        sh.setTextSize(15);
        sh.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        sh.setGravity(Gravity.CENTER);
        sh.setContentDescription(str("d_on"));
        sh.setLayoutParams(new LinearLayout.LayoutParams(dp(44), dp(44)));
        final Runnable paintSh = () -> {
            boolean on = Prefs.dialect(this);
            sh.setTextColor(on ? theme.accentOn : theme.text);
            sh.setBackground(ovalBg(on ? theme.accent : Color.TRANSPARENT, theme.special));
            sh.setAlpha(on ? 1f : 0.7f);
        };
        paintSh.run();
        sh.setOnClickListener(v -> {
            Prefs.setDialect(this, !Prefs.dialect(this));
            paintSh.run();
            toast(str("d_on") + ": " + (Prefs.dialect(this) ? "ON" : "OFF"));
        });
        bar.addView(sh);

        status = new TextView(this);
        status.setTextColor(theme.text);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        status.setSingleLine(true);
        status.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1f));
        bar.addView(status);

        micBtn = null;
        micIcon = null;
        if (micOn) {
            micBtn = new FrameLayout(this);
            micIcon = new ImageView(this);
            micIcon.setImageResource(R.drawable.ic_mic);
            micIcon.setPadding(dp(9), dp(9), dp(9), dp(9));
            micIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            micBtn.addView(micIcon, new FrameLayout.LayoutParams(MATCH, MATCH));
            micBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(42), dp(42)));
            micBtn.setOnClickListener(v -> toggleDictation());
            micBtn.setOnTouchListener(new MicTouch());
            bar.addView(micBtn);
        }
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

        if (page == P_NUM) {
            buildNumpad(col);
            return col;
        }
        if (page != P_LETTERS || numRow) {
            LinearLayout nums = row();
            for (String d : "1 2 3 4 5 6 7 8 9 0".split(" ")) {
                KeyView k = mk(d, 0, 1f, K_LETTER);
                k.tv.setTextSize(19 * keyScale);
                bind(k, () -> typeText(d), null, null, false, false, true, false);
                nums.addView(k);
            }
            col.addView(nums);
        }

        if (page == P_LETTERS) {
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
            float side = Math.max(1.5f, (w - r3.length) / 2f);
            shiftKey = mk(null, R.drawable.ic_shift, side, K_SPECIAL);
            shiftKey.setContentDescription(str("shift"));
            bind(shiftKey, this::onShift, null, null, false, false);
            c.addView(shiftKey);
            for (String s : r3) c.addView(letterKey(s));
            c.addView(backKey(side));
            col.addView(c);
        } else if (page == P_SYM1) {
            col.addView(symRow(Layouts.SYM1[0].split(" ")));
            LinearLayout b = row();
            String[] r = Layouts.SYM1[1].split(" ");
            float side = (10 - r.length) / 2f;
            b.addView(sideKey("=\\<", side, () -> {
                page = P_SYM2;
                showKeyboard();
            }));
            for (String s : r) b.addView(symKey(s));
            b.addView(backKey(side));
            col.addView(b);
        } else {
            col.addView(symRow(Layouts.SYM2[0].split(" ")));
            col.addView(symRow(Layouts.SYM2[1].split(" ")));
            LinearLayout c = row();
            String[] r = Layouts.SYM2[2].split(" ");
            float side = (10 - r.length) / 2f;
            c.addView(sideKey("?123", side, () -> {
                page = P_SYM1;
                showKeyboard();
            }));
            for (String s : r) c.addView(symKey(s));
            c.addView(backKey(side));
            col.addView(c);
        }
        col.addView(bottomRow());
        return col;
    }

    private void buildNumpad(LinearLayout col) {
        String[][] cells = {
                {"+", "1", "2", "3", "#del"},
                {"-", "4", "5", "6", "#space"},
                {"*", "7", "8", "9", "="},
                {"#abc", ",", "0", ".", "#enter"},
        };
        for (String[] r : cells) {
            LinearLayout row = row();
            for (String c : r) {
                KeyView k;
                switch (c) {
                    case "#del":
                        k = backKey(1f);
                        break;
                    case "#space":
                        k = mk(str("space"), 0, 1f, K_SPECIAL);
                        k.tv.setTextSize(13 * keyScale);
                        bind(k, this::onSpace, null, null, false, false, false, true);
                        break;
                    case "#enter":
                        k = mk(null, R.drawable.ic_enter, 1f, K_ACCENT);
                        k.setContentDescription(str("enter"));
                        bind(k, this::enter, null, null, false, false);
                        break;
                    case "#abc":
                        k = mk("ABC", 0, 1f, K_PILL);
                        k.tv.setTextSize(15 * keyScale);
                        bind(k, () -> {
                            page = P_LETTERS;
                            showKeyboard();
                        }, null, null, false, false);
                        break;
                    default:
                        boolean digit = Character.isDigit(c.charAt(0));
                        k = mk(c, 0, 1f, digit ? K_LETTER : K_SPECIAL);
                        k.tv.setTextSize((digit ? 26 : 22) * keyScale);
                        final String text = c;
                        bind(k, () -> typeText(text), null, Layouts.symAlts(c), false, false, true, false);
                        break;
                }
                row.addView(k);
            }
            col.addView(row);
        }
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
        bind(k, () -> typeLetter(s), null, Layouts.alts(lang, s), true, false, true, false);
        letterKeys.add(k);
        return k;
    }

    private LinearLayout symRow(String[] keys) {
        LinearLayout r = row();
        float pad = (10 - keys.length) / 2f;
        if (pad > 0) r.addView(spacer(pad));
        for (String s : keys) r.addView(symKey(s));
        if (pad > 0) r.addView(spacer(pad));
        return r;
    }

    private KeyView symKey(String s) {
        KeyView k = mk(s, 0, 1f, K_LETTER);
        k.tv.setTextSize(22 * keyScale);
        bind(k, () -> typeText(s), null, Layouts.symAlts(s), false, false, true, false);
        return k;
    }

    private KeyView sideKey(String label, float weight, Runnable action) {
        KeyView k = mk(label, 0, weight, K_PILL);
        k.tv.setTextSize(15 * keyScale);
        bind(k, action, null, null, false, false);
        return k;
    }

    private KeyView backKey(float weight) {
        KeyView k = mk(null, R.drawable.ic_backspace, weight, K_SPECIAL);
        k.setContentDescription(str("delete"));
        bind(k, this::del, null, null, false, true);
        return k;
    }

    private View bottomRow() {
        LinearLayout r = row();
        boolean letters = page == P_LETTERS;
        KeyView sym = mk(letters ? "?123" : "ABC", 0, 1.5f, K_PILL);
        sym.tv.setTextSize(15 * keyScale);
        bind(sym, () -> {
            page = letters ? P_SYM1 : P_LETTERS;
            showKeyboard();
        }, null, null, false, false);
        r.addView(sym);

        KeyView comma = mk(",", 0, 1f, K_LETTER);
        comma.setHint("\u263A", theme.text);
        bind(comma, () -> typeText(","), this::showEmoji, null, false, false);
        r.addView(comma);

        if (letters) {
            KeyView globe = mk(null, R.drawable.ic_globe, 1f, K_SPECIAL);
            globe.setContentDescription(str("switchlang"));
            bind(globe, this::nextLang, this::pickIme, null, false, false);
            r.addView(globe);
        } else {
            KeyView num = mk("12\n34", 0, 1f, K_SPECIAL);
            num.tv.setTextSize(13 * keyScale);
            num.tv.setLineSpacing(0, 0.95f);
            num.setContentDescription("1234");
            bind(num, () -> {
                page = P_NUM;
                showKeyboard();
            }, null, null, false, false);
            r.addView(num);
        }

        KeyView space = mk(Prefs.LANG_NAMES[lang], 0, 4f, K_LETTER);
        space.tv.setTextSize(14 * keyScale);
        space.tv.setAlpha(0.7f);
        space.setContentDescription(str("space") + ", " + Prefs.LANG_NAMES[lang]);
        bind(space, this::onSpace, this::pickIme, null, false, false, false, true);
        r.addView(space);

        KeyView dot = mk(".", 0, 1f, K_LETTER);
        bind(dot, () -> typeText("."), null, Layouts.punct(lang), false, false);
        r.addView(dot);

        KeyView enter = mk(null, R.drawable.ic_enter, 1.5f, K_ACCENT);
        enter.setContentDescription(str("enter"));
        bind(enter, this::enter, null, null, false, false);
        r.addView(enter);
        return r;
    }

    // ---------------------------------------------------------------- matn kiritish

    private boolean capsWanted() {
        if (!autoCap) return false;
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
        if (shift == LOCK || page != P_LETTERS) return;
        int want = capsWanted() ? ONE : OFF;
        if (want != shift) {
            shift = want;
            refreshShift();
        }
    }

    private void typeLetter(String s) { commit(shift != OFF ? s.toUpperCase(Locale.ROOT) : s); }

    private void typeText(String s) { commit(s); }

    private void onSpace() {
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        long now = SystemClock.uptimeMillis();
        if (dblSpace && now - lastSpace < 500) {
            CharSequence before = ic.getTextBeforeCursor(2, 0);
            if (before != null && before.length() == 2 && before.charAt(1) == ' '
                    && !Character.isWhitespace(before.charAt(0))
                    && ".!?,;:".indexOf(before.charAt(0)) < 0) {
                ic.deleteSurroundingText(1, 0);
                ic.commitText(". ", 1);
                lastSpace = 0;
                afterCommit();
                return;
            }
        }
        lastSpace = now;
        commit(" ");
    }

    private void moveCursor(int dir) {
        sendDownUpKeyEvents(dir > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT);
    }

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
                sig = Prefs.signature(this);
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

    // ---------------------------------------------------------------- bufer

    private void captureClip() {
        if (clipboard == null || !Prefs.clipOn(this)) return;
        try {
            ClipData d = clipboard.getPrimaryClip();
            if (d == null || d.getItemCount() == 0) return;
            android.content.ClipDescription desc = d.getDescription();
            if (desc != null && desc.getExtras() != null
                    && desc.getExtras().getBoolean("android.content.extra.IS_SENSITIVE")) return;
            CharSequence t = d.getItemAt(0).coerceToText(this);
            if (t != null && t.length() > 0 && t.length() <= 2000) Clips.add(this, t.toString());
        } catch (Exception ignored) { }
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
                    feedback();
                    int st = dictation.state();
                    if (st == Dictation.LISTENING) {
                        stopDictation();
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
                        stopDictation();
                    }
                    return true;
                default:
                    return true;
            }
        }
    }

    private void toggleDictation() {
        int st = dictation.state();
        if (st == Dictation.LISTENING) { stopDictation(); }
        else if (st == Dictation.IDLE) startDictation();
    }

    private void stopDictation() {
        dictation.stop();
        // tugash signali yozib olish to'xtagandan keyin chiqadi, shunda yozuvga aralashmaydi
        if (Prefs.beep(this)) main.postDelayed(() -> Beep.play(false), 200);
    }

    private boolean startDictation() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            toast(str("micperm"));
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            requestHideSelf(0);
            return false;
        }
        int vl = Prefs.voiceLang(this);
        final int dl = vl >= 0 && vl < Layouts.ASR.length ? vl : lang;
        if (Prefs.beep(this)) {
            Beep.play(true);
            main.postDelayed(() -> {
                if (dictation.state() == Dictation.IDLE) dictation.start(Layouts.ASR_MODEL[dl], Layouts.ASR[dl]);
            }, 170);
            return true;
        }
        dictation.start(Layouts.ASR_MODEL[dl], Layouts.ASR[dl]);
        return dictation.state() == Dictation.LISTENING;
    }

    private void updateMic(int state) {
        if (status == null) return;
        status.setText(state == Dictation.LISTENING ? str("listening")
                : (state == Dictation.WORKING ? str("working") : ""));
        if (micBtn == null || micIcon == null) return;
        int bg = state == Dictation.LISTENING ? 0xFFD93025
                : (state == Dictation.WORKING ? theme.accent : theme.special);
        int fg = state == Dictation.LISTENING ? Color.WHITE
                : (state == Dictation.WORKING ? theme.accentOn : theme.text);
        micBtn.setBackground(ovalBg(bg, Theme.mix(bg, Color.WHITE, 0.2f)));
        micIcon.setColorFilter(fg);
        micBtn.setContentDescription(state == Dictation.LISTENING ? str("stop") : str("voice"));
    }

    private void insertDictated(String t) {
        if (t == null || t.isEmpty()) {
            toast(str("nospeech"));
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        CharSequence before = ic.getTextBeforeCursor(1, 0);
        boolean space = spaceBefore && before != null && before.length() == 1
                && !Character.isWhitespace(before.charAt(0));
        ic.commitText(space ? " " + t : t, 1);
        afterCommit();
    }

    // ---------------------------------------------------------------- emoji, bufer va mavzu panellari

    private LinearLayout panel() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(3), dp(4), dp(3), dp(6));
        col.setLayoutParams(new FrameLayout.LayoutParams(MATCH, panelH()));
        return col;
    }

    private LinearLayout.LayoutParams wideLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(84), MATCH);
        lp.setMargins(dp(2.5f), dp(2.5f), dp(2.5f), dp(2.5f));
        return lp;
    }

    private View bottomBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(48)));
        KeyView abc = mk("ABC", 0, 1f, K_PILL);
        abc.tv.setTextSize(15 * keyScale);
        abc.setLayoutParams(wideLp());
        bind(abc, this::showKeyboard, null, null, false, false);
        bar.addView(abc);
        bar.addView(spacer(1f));
        KeyView back = mk(null, R.drawable.ic_backspace, 1f, K_SPECIAL);
        back.setContentDescription(str("delete"));
        back.setLayoutParams(wideLp());
        bind(back, this::del, null, null, false, true);
        bar.addView(back);
        return bar;
    }

    private void showPanel(View v) {
        content.removeAllViews();
        content.addView(v);
    }

    private void showEmoji() { showEmojiCat(0); }

    private void showEmojiCat(int cat) {
        LinearLayout col = panel();
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(42)));
        for (int i = 0; i < Emoji.TABS.length; i++) {
            final int idx = i;
            TextView t = new TextView(this);
            t.setText(Emoji.TABS[i]);
            t.setTextSize(21);
            t.setGravity(Gravity.CENTER);
            t.setContentDescription(str("emoji") + " " + (i + 1));
            if (i == cat) t.setBackground(shape(theme.key, 10));
            t.setLayoutParams(new LinearLayout.LayoutParams(0, MATCH, 1f));
            t.setOnClickListener(v -> showEmojiCat(idx));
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
                t.setTextSize(28);
                t.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1f));
                if (i + j < items.length) {
                    final String e = items[i + j];
                    t.setText(e);
                    t.setContentDescription(e);
                    t.setOnClickListener(v -> {
                        feedback();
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
        showPanel(col);
    }

    private void showClipboard() {
        LinearLayout col = panel();
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setLayoutParams(new LinearLayout.LayoutParams(MATCH, dp(42)));

        TextView title = new TextView(this);
        title.setText(str("clipboard"));
        title.setTextColor(theme.text);
        title.setTextSize(17);
        title.setPadding(dp(8), 0, 0, 0);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, WRAP, 1f));
        head.addView(title);

        TextView paste = chip(str("clippaste"));
        paste.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.performContextMenuAction(android.R.id.paste);
        });
        head.addView(paste);
        TextView clear = chip(str("clipclear"));
        clear.setOnClickListener(v -> {
            Clips.clear(this);
            showClipboard();
        });
        head.addView(clear);
        col.addView(head);

        ScrollView sv = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        List<String> items = Clips.list(this);
        if (items.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(str("clipempty"));
            empty.setTextColor(theme.text);
            empty.setAlpha(0.7f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(40), dp(12), 0);
            list.addView(empty);
        }
        for (String s : items) {
            TextView t = new TextView(this);
            t.setText(s);
            t.setTextColor(theme.text);
            t.setTextSize(16);
            t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.END);
            t.setPadding(dp(14), dp(10), dp(14), dp(10));
            t.setBackground(keyBg(theme.key, 10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(MATCH, WRAP);
            lp.setMargins(dp(4), dp(3), dp(4), dp(3));
            t.setLayoutParams(lp);
            t.setOnClickListener(v -> {
                feedback();
                commit(s);
            });
            list.addView(t);
        }
        sv.addView(list);
        col.addView(sv, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        col.addView(bottomBar());
        showPanel(col);
    }

    private TextView chip(String label) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(theme.accentOn);
        t.setTextSize(14);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(7), dp(14), dp(7));
        t.setBackground(shape(theme.accent, 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(WRAP, WRAP);
        lp.setMargins(dp(4), 0, dp(4), 0);
        t.setLayoutParams(lp);
        return t;
    }

    private void showThemes() {
        LinearLayout col = panel();
        TextView title = new TextView(this);
        title.setText(str("choosetheme"));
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
        showPanel(col);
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
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(70), dp(40));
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
        label.setText(str("t" + idx));
        label.setTextColor(theme.text);
        label.setTextSize(13);
        label.setGravity(Gravity.CENTER);
        cell.addView(label);

        cell.setContentDescription(str("theme") + ": " + str("t" + idx));
        cell.setOnClickListener(v -> {
            Prefs.setTheme(this, idx);
            loadPrefs();
            rebuildAll();
        });
        return cell;
    }
}
