package uz.klavish;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private LinearLayout box;

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void header(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(20);
        t.setPadding(0, dp(22), 0, dp(6));
        t.setFocusable(true);
        box.addView(t);
    }

    private void text(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(16);
        box.addView(t);
    }

    private void button(String s, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        box.addView(b);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView sv = new ScrollView(this);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(28), dp(20), dp(28));
        sv.addView(box);

        TextView title = new TextView(this);
        title.setText("Klavish");
        title.setTextSize(32);
        title.setFocusable(true);
        box.addView(title);
        text("O'zbekcha (lotin va kirill), ruscha va inglizcha klaviatura. "
                + "Mikrofon tugmasi bilan gapirib yozish ham bor. Ovoz telefondan tashqariga chiqmaydi.");

        header("Boshlash");
        button("1. Klaviaturani yoqish", v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        button("2. Klaviaturani tanlash", v -> {
            InputMethodManager imm = getSystemService(InputMethodManager.class);
            if (imm != null) imm.showInputMethodPicker();
        });
        button("3. Mikrofonga ruxsat berish", v ->
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1));

        header("Tillar");
        for (int i = 0; i < Prefs.LANG_IDS.length; i++) {
            final int idx = i;
            CheckBox c = new CheckBox(this);
            c.setText(Prefs.LANG_NAMES[i]);
            c.setTextSize(18);
            c.setChecked(Prefs.langOn(this, i));
            c.setOnCheckedChangeListener((b, on) -> {
                if (!on && Integer.bitCount(Prefs.langMask(this)) <= 1) {
                    b.setChecked(true);
                    Toast.makeText(this, "Kamida bitta til qolishi kerak", Toast.LENGTH_SHORT).show();
                    return;
                }
                Prefs.setLangOn(this, idx, on);
            });
            box.addView(c);
        }

        header("Mavzu");
        RadioGroup group = new RadioGroup(this);
        int current = Prefs.theme(this);
        for (int i = 0; i < Theme.ALL.length; i++) {
            RadioButton r = new RadioButton(this);
            r.setId(View.generateViewId());
            r.setText(Theme.ALL[i].name);
            r.setTextSize(18);
            r.setTag(i);
            group.addView(r);
            if (i == current) group.check(r.getId());
        }
        group.setOnCheckedChangeListener((g, id) -> {
            View v = g.findViewById(id);
            if (v != null) Prefs.setTheme(this, (Integer) v.getTag());
        });
        box.addView(group);

        Switch haptic = new Switch(this);
        haptic.setText("Tugma bosilganda tebranish");
        haptic.setTextSize(18);
        haptic.setChecked(Prefs.haptic(this));
        haptic.setOnCheckedChangeListener((b, on) -> Prefs.setHaptic(this, on));
        haptic.setPadding(0, dp(12), 0, dp(12));
        box.addView(haptic);

        header("Sinab ko'ring");
        EditText test = new EditText(this);
        test.setHint("Shu yerga yozing");
        test.setMinLines(3);
        box.addView(test);

        header("Dasturchi");
        button("karnod \u00B7 Telegram kanal", v ->
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/karnod55"))));
        text("Ovozli yozish TinyASR dvigateli bilan ishlaydi (GPL-3.0).");

        setContentView(sv);
    }
}
