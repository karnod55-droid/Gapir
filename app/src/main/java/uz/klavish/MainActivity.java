package uz.klavish;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Sozlamalar: Gboard uslubida. Tizim mavzusiga (qorong'i/yorug') moslashadi. */
public class MainActivity extends Activity {
    private static final int HOME = 0, LANGS = 1, PREFS = 2, THEMES = 3, VOICE = 4, PRIVACY = 5, ABOUT = 6;
    private static final String CHANNEL = "https://t.me/karnod55";
    private static final String SOURCE = "https://github.com/karnod55-droid/Gapir";

    private int screen = HOME;
    private boolean dark;
    private int cBg, cCard, cCardPressed, cText, cSub, cIcon;
    private LinearLayout content;

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private String str(String k) { return S.g(this, k); }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        dark = Build.VERSION.SDK_INT < 29
                || (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        if (dark) {
            cBg = 0xFF3A3B3E;
            cCard = 0xFF262628;
            cCardPressed = 0xFF313134;
            cText = 0xFFFFFFFF;
            cSub = 0xFFB5B6BA;
            cIcon = 0xFFA9AAAE;
        } else {
            cBg = 0xFFEEEEF1;
            cCard = 0xFFFFFFFF;
            cCardPressed = 0xFFE4E4E8;
            cText = 0xFF1B1B1D;
            cSub = 0xFF5F6368;
            cIcon = 0xFF5F6368;
        }
        getWindow().setStatusBarColor(cBg);
        getWindow().setNavigationBarColor(cBg);
        if (!dark) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        }
        show(HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (content != null) show(screen);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        show(screen);
    }

    @Override
    public void onBackPressed() {
        if (screen != HOME) show(HOME);
        else super.onBackPressed();
    }

    // ---------------------------------------------------------------- qurilish bloklari

    private void show(int s) {
        screen = s;
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(cBg);

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(16), dp(14), dp(16), dp(10));
        ImageView back = new ImageView(this);
        back.setImageResource(R.drawable.ic_back);
        back.setColorFilter(cText);
        back.setPadding(dp(14), dp(14), dp(14), dp(14));
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(cCard);
        back.setBackground(circle);
        back.setContentDescription(str("back"));
        back.setOnClickListener(v -> {
            if (screen != HOME) show(HOME); else finish();
        });
        head.addView(back, new LinearLayout.LayoutParams(dp(52), dp(52)));
        TextView title = new TextView(this);
        title.setText(titleOf(s));
        title.setTextColor(cText);
        title.setTextSize(26);
        title.setPadding(dp(20), 0, 0, 0);
        head.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        page.addView(head);

        ScrollView sv = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16), dp(6), dp(16), dp(28));
        sv.addView(content);
        page.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        switch (s) {
            case LANGS: buildLangs(); break;
            case PREFS: buildPrefs(); break;
            case THEMES: buildThemes(); break;
            case VOICE: buildVoice(); break;
            case PRIVACY: buildPrivacy(); break;
            case ABOUT: buildAbout(); break;
            default: buildHome(); break;
        }
        setContentView(page);
    }

    private String titleOf(int s) {
        switch (s) {
            case LANGS: return str("languages");
            case PREFS: return str("prefs");
            case THEMES: return str("theme");
            case VOICE: return str("voice");
            case PRIVACY: return str("privacy");
            case ABOUT: return str("about");
            default: return str("title");
        }
    }

    private StateListDrawable rowBg(int i, int n) {
        float big = dp(26), small = dp(5);
        float top = i == 0 ? big : small;
        float bottom = i == n - 1 ? big : small;
        float[] r = {top, top, top, top, bottom, bottom, bottom, bottom};
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(cCard);
        normal.setCornerRadii(r);
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(cCardPressed);
        pressed.setCornerRadii(r);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed}, pressed);
        s.addState(new int[]{}, normal);
        return s;
    }

    /** Bir guruh qatorlar: Gboard'dagidek yumaloq burchakli kartalar. */
    private void group(List<View> rows) {
        if (rows.isEmpty()) return;
        LinearLayout g = new LinearLayout(this);
        g.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < rows.size(); i++) {
            View r = rows.get(i);
            r.setBackground(rowBg(i, rows.size()));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.topMargin = dp(3);
            g.addView(r, lp);
        }
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp(16);
        content.addView(g, glp);
    }

    private LinearLayout rowBase() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(22), dp(16), dp(20), dp(16));
        r.setMinimumHeight(dp(68));
        return r;
    }

    private View row(int icon, String title, String sub, View trailing, Runnable click) {
        LinearLayout r = rowBase();
        ImageView ic = new ImageView(this);
        if (icon != 0) {
            ic.setImageResource(icon);
            ic.setColorFilter(cIcon);
        }
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(26), dp(26));
        ilp.rightMargin = dp(22);
        ic.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        r.addView(ic, ilp);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(cText);
        t.setTextSize(18);
        texts.addView(t);
        if (sub != null && !sub.isEmpty()) {
            TextView st = new TextView(this);
            st.setText(sub);
            st.setTextColor(cSub);
            st.setTextSize(14);
            st.setPadding(0, dp(2), 0, 0);
            texts.addView(st);
        }
        r.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (trailing != null) r.addView(trailing);
        if (click != null) {
            r.setClickable(true);
            r.setOnClickListener(v -> click.run());
        }
        return r;
    }

    private View switchRow(int icon, String title, String sub, boolean value, Consumer<Boolean> onChange) {
        Switch sw = new Switch(this);
        sw.setChecked(value);
        sw.setClickable(false);
        sw.setFocusable(false);
        View r = row(icon, title, sub, sw, null);
        r.setClickable(true);
        r.setOnClickListener(v -> {
            boolean now = !sw.isChecked();
            sw.setChecked(now);
            onChange.accept(now);
        });
        return r;
    }

    private View sliderRow(String title, int min, int max, int value, String unit, IntConsumer onChange) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.VERTICAL);
        r.setPadding(dp(22), dp(14), dp(22), dp(10));
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(cText);
        t.setTextSize(18);
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView val = new TextView(this);
        val.setText(value + unit);
        val.setTextColor(cSub);
        val.setTextSize(16);
        top.addView(val);
        r.addView(top);
        SeekBar sb = new SeekBar(this);
        sb.setMax(max - min);
        sb.setProgress(value - min);
        sb.setContentDescription(title);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar b, int p, boolean fromUser) {
                val.setText((p + min) + unit);
                if (fromUser) onChange.accept(p + min);
            }

            @Override public void onStartTrackingTouch(SeekBar b) { }

            @Override public void onStopTrackingTouch(SeekBar b) { }
        });
        r.addView(sb);
        return r;
    }

    private void text(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(cText);
        t.setTextSize(16);
        t.setLineSpacing(0, 1.15f);
        t.setPadding(dp(22), dp(20), dp(22), dp(20));
        List<View> one = new ArrayList<>();
        one.add(t);
        group(one);
    }

    // ---------------------------------------------------------------- ekranlar

    private boolean keyboardEnabled() {
        InputMethodManager imm = getSystemService(InputMethodManager.class);
        if (imm == null) return false;
        for (InputMethodInfo i : imm.getEnabledInputMethodList()) {
            if (i.getPackageName().equals(getPackageName())) return true;
        }
        return false;
    }

    private boolean keyboardSelected() {
        String cur = Settings.Secure.getString(getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        return cur != null && cur.startsWith(getPackageName() + "/");
    }

    private String enabledLangs() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Prefs.LANG_IDS.length; i++) {
            if (!Prefs.langOn(this, i)) continue;
            if (sb.length() > 0) sb.append(", ");
            sb.append(str(Prefs.LANG_KEYS[i]));
        }
        return sb.toString();
    }

    private void buildHome() {
        List<View> setup = new ArrayList<>();
        if (!keyboardEnabled()) {
            setup.add(row(R.drawable.ic_keyboard, str("setup_enable"), str("setup_enable_sub"), null, () ->
                    startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))));
        } else if (!keyboardSelected()) {
            setup.add(row(R.drawable.ic_keyboard, str("setup_choose"), str("setup_choose_sub"), null, () -> {
                InputMethodManager imm = getSystemService(InputMethodManager.class);
                if (imm != null) imm.showInputMethodPicker();
            }));
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            setup.add(row(R.drawable.ic_mic, str("setup_mic"), str("setup_mic_sub"), null, () ->
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1)));
        }
        group(setup);

        List<View> a = new ArrayList<>();
        a.add(row(R.drawable.ic_globe, str("languages"), enabledLangs(), null, () -> show(LANGS)));
        a.add(row(R.drawable.ic_tune, str("prefs"), null, null, () -> show(PREFS)));
        a.add(row(R.drawable.ic_palette, str("theme"), str("t" + Math.min(Prefs.theme(this), Theme.ALL.length - 1)),
                null, () -> show(THEMES)));
        group(a);

        List<View> b = new ArrayList<>();
        b.add(row(R.drawable.ic_mic, str("voice"), Prefs.mic(this) ? str("on") : str("off"), null, () -> show(VOICE)));
        group(b);

        List<View> c = new ArrayList<>();
        c.add(row(R.drawable.ic_privacy, str("privacy"), null, null, () -> show(PRIVACY)));
        c.add(row(R.drawable.ic_share, str("share"), null, null, this::shareApp));
        c.add(row(R.drawable.ic_info, str("about"), null, null, () -> show(ABOUT)));
        group(c);

        List<View> d = new ArrayList<>();
        d.add(row(R.drawable.ic_send, str("developer"), str("dev_sub"), null, () -> open(CHANNEL)));
        group(d);

        EditText et = new EditText(this);
        et.setHint(str("try"));
        et.setHintTextColor(cSub);
        et.setTextColor(cText);
        et.setTextSize(18);
        et.setMinLines(3);
        et.setGravity(Gravity.TOP);
        et.setBackground(null);
        et.setPadding(dp(22), dp(18), dp(22), dp(18));
        List<View> e = new ArrayList<>();
        e.add(et);
        group(e);
    }

    private void buildLangs() {
        List<View> rows = new ArrayList<>();
        for (int i = 0; i < Prefs.LANG_IDS.length; i++) {
            final int idx = i;
            rows.add(switchRow(0, Prefs.LANG_NAMES[i] + " \u00B7 " + str(Prefs.LANG_KEYS[i]), null,
                    Prefs.langOn(this, i), on -> {
                        if (!on && Prefs.langCount(this) <= 1) {
                            Toast.makeText(this, str("atleast1"), Toast.LENGTH_SHORT).show();
                            show(LANGS);
                            return;
                        }
                        Prefs.setLangOn(this, idx, on);
                    }));
        }
        group(rows);
    }

    private void buildPrefs() {
        List<View> lg = new ArrayList<>();
        int ui = Prefs.uiLang(this);
        final String[] names = {str("p_auto"), "English", "O'zbekcha", "\u0420\u0443\u0441\u0441\u043A\u0438\u0439"};
        lg.add(row(R.drawable.ic_globe, str("p_applang"), names[ui], null, () ->
                new AlertDialog.Builder(this).setTitle(str("p_applang")).setItems(names, (dlg, which) -> {
                    Prefs.setUiLang(this, which);
                    show(PREFS);
                }).show()));
        group(lg);

        List<View> fb = new ArrayList<>();
        fb.add(switchRow(R.drawable.ic_tune, str("p_vib"), null, Prefs.vib(this), on -> {
            Prefs.setVib(this, on);
            show(PREFS);
        }));
        if (Prefs.vib(this)) {
            fb.add(sliderRow(str("p_vibstr"), 1, 10, Prefs.vibStrength(this), "", v -> Prefs.setVibStrength(this, v)));
        }
        fb.add(switchRow(R.drawable.ic_tune, str("p_sound"), null, Prefs.sound(this), on -> {
            Prefs.setSound(this, on);
            show(PREFS);
        }));
        if (Prefs.sound(this)) {
            fb.add(sliderRow(str("p_vol"), 5, 100, Prefs.soundVol(this), "%", v -> Prefs.setSoundVol(this, v)));
        }
        group(fb);

        List<View> lay = new ArrayList<>();
        lay.add(sliderRow(str("p_keysize"), 80, 150, Prefs.keySize(this), "%", v -> Prefs.setKeySize(this, v)));
        lay.add(sliderRow(str("p_height"), 80, 140, Prefs.height(this), "%", v -> Prefs.setHeight(this, v)));
        lay.add(switchRow(0, str("p_numrow"), null, Prefs.numRow(this), on -> Prefs.setNumRow(this, on)));
        lay.add(switchRow(0, str("p_preview"), null, Prefs.preview(this), on -> Prefs.setPreview(this, on)));
        group(lay);

        List<View> typ = new ArrayList<>();
        typ.add(switchRow(0, str("p_autocap"), null, Prefs.autoCap(this), on -> Prefs.setAutoCap(this, on)));
        typ.add(switchRow(0, str("p_dbl"), null, Prefs.dblSpace(this), on -> Prefs.setDblSpace(this, on)));
        typ.add(switchRow(0, str("p_swipe"), null, Prefs.spaceSwipe(this), on -> Prefs.setSpaceSwipe(this, on)));
        typ.add(switchRow(0, str("p_clip"), null, Prefs.clipOn(this), on -> Prefs.setClipOn(this, on)));
        typ.add(sliderRow(str("p_delay"), 200, 600, Prefs.longDelay(this), " ms", v -> Prefs.setLongDelay(this, v)));
        group(typ);
    }

    private void buildThemes() {
        int cur = Math.min(Prefs.theme(this), Theme.ALL.length - 1);
        int per = 3;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(10), dp(14), dp(10), dp(10));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(cCard);
        bg.setCornerRadius(dp(26));
        box.setBackground(bg);
        for (int start = 0; start < Theme.ALL.length; start += per) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < per; j++) {
                int idx = start + j;
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (idx >= Theme.ALL.length) {
                    r.addView(new View(this), lp);
                    continue;
                }
                r.addView(themeCell(idx, idx == cur), lp);
            }
            box.addView(r);
        }
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(16);
        content.addView(box, blp);
    }

    private View themeCell(final int idx, boolean selected) {
        final Theme t = Theme.ALL[idx];
        LinearLayout cell = new LinearLayout(this);
        cell.setOrientation(LinearLayout.VERTICAL);
        cell.setGravity(Gravity.CENTER_HORIZONTAL);
        cell.setPadding(dp(4), dp(6), dp(4), dp(8));

        LinearLayout prev = new LinearLayout(this);
        prev.setOrientation(LinearLayout.VERTICAL);
        prev.setGravity(Gravity.CENTER);
        GradientDrawable pbg = new GradientDrawable();
        pbg.setColor(t.bg);
        pbg.setCornerRadius(dp(14));
        pbg.setStroke(dp(selected ? 3 : 1), selected ? t.accent : Theme.mix(t.bg, t.text, 0.3f));
        prev.setBackground(pbg);
        for (int row = 0; row < 3; row++) {
            LinearLayout kr = new LinearLayout(this);
            kr.setOrientation(LinearLayout.HORIZONTAL);
            kr.setGravity(Gravity.CENTER);
            for (int k = 0; k < 5; k++) {
                View key = new View(this);
                GradientDrawable kg = new GradientDrawable();
                kg.setColor(row == 2 && k == 4 ? t.accent : t.key);
                kg.setCornerRadius(dp(3));
                key.setBackground(kg);
                LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(dp(14), dp(11));
                klp.setMargins(dp(2), dp(2), dp(2), dp(2));
                kr.addView(key, klp);
            }
            prev.addView(kr);
        }
        cell.addView(prev, new LinearLayout.LayoutParams(dp(100), dp(78)));

        TextView label = new TextView(this);
        label.setText(str("t" + idx));
        label.setTextColor(cText);
        label.setTextSize(15);
        label.setPadding(0, dp(6), 0, 0);
        cell.addView(label);

        cell.setContentDescription(str("t" + idx));
        cell.setClickable(true);
        cell.setOnClickListener(v -> {
            Prefs.setTheme(this, idx);
            show(THEMES);
        });
        return cell;
    }

    private void buildVoice() {
        List<View> a = new ArrayList<>();
        a.add(switchRow(R.drawable.ic_mic, str("v_mic"), str("v_mic_sub"), Prefs.mic(this),
                on -> Prefs.setMic(this, on)));
        final String[] vn = new String[Prefs.LANG_NAMES.length + 1];
        vn[0] = str("v_follow");
        for (int k = 0; k < Prefs.LANG_NAMES.length; k++) vn[k + 1] = Prefs.LANG_NAMES[k];
        int vl = Prefs.voiceLang(this);
        a.add(row(R.drawable.ic_globe, str("v_lang"), vn[vl + 1], null, () ->
                new AlertDialog.Builder(this).setTitle(str("v_lang")).setItems(vn, (dlg, which) -> {
                    Prefs.setVoiceLang(this, which - 1);
                    show(VOICE);
                }).show()));
        a.add(switchRow(R.drawable.ic_tune, str("v_beep"), str("v_beep_sub"), Prefs.beep(this), on -> Prefs.setBeep(this, on)));
        a.add(switchRow(0, str("v_space"), null, Prefs.spaceBefore(this), on -> Prefs.setSpaceBefore(this, on)));
        group(a);

        List<View> dl = new ArrayList<>();
        dl.add(switchRow(R.drawable.ic_tune, str("d_on"), str("d_on_sub"), Prefs.dialect(this), on -> {
            Prefs.setDialect(this, on);
        }));
        dl.add(switchRow(0, str("d_prog"), null, Prefs.dialectProg(this), on -> Prefs.setDialectProg(this, on)));
        dl.add(switchRow(0, str("d_pron"), null, Prefs.dialectPron(this), on -> Prefs.setDialectPron(this, on)));
        dl.add(switchRow(0, str("d_words"), null, Prefs.dialectWords(this), on -> Prefs.setDialectWords(this, on)));
        dl.add(row(R.drawable.ic_keyboard, str("d_custom"), str("d_custom_sub"), null, () -> {
            final EditText box = new EditText(this);
            box.setText(Prefs.dialectCustom(this));
            box.setHint(str("d_hint"));
            box.setMinLines(5);
            box.setGravity(Gravity.TOP);
            new AlertDialog.Builder(this).setTitle(str("d_custom")).setView(box)
                    .setPositiveButton(str("ok"), (dlg, w) -> Prefs.setDialectCustom(this, box.getText().toString()))
                    .setNegativeButton(android.R.string.cancel, null).show();
        }));
        group(dl);

        List<View> b = new ArrayList<>();
        b.add(row(R.drawable.ic_globe, str("v_langs"), str("v_langs_sub"), null, null));
        b.add(row(R.drawable.ic_info, str("v_howto"), str("v_howto_sub"), null, null));
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            b.add(row(R.drawable.ic_mic, str("setup_mic"), str("setup_mic_sub"), null, () ->
                    requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1)));
        }
        group(b);
    }

    private void buildPrivacy() {
        text(str("privacy_text"));
    }

    private void buildAbout() {
        String version = "";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) { }
        List<View> a = new ArrayList<>();
        a.add(row(R.drawable.ic_info, "Klavish", str("version") + " " + version, null, null));
        a.add(row(R.drawable.ic_send, str("developer"), str("dev_sub"), null, () -> open(CHANNEL)));
        a.add(row(R.drawable.ic_keyboard, str("source"), SOURCE, null, () -> open(SOURCE)));
        group(a);
        text(str("license"));
    }

    private void shareApp() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT, str("share_text") + "\n" + SOURCE);
        startActivity(Intent.createChooser(i, str("share")));
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) { }
    }
}
