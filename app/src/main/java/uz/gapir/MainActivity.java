package uz.gapir;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 96, 48, 48);

        TextView text = new TextView(this);
        text.setTextSize(18);
        text.setText(getString(R.string.about)
                + "\n\n1. Mikrofonga ruxsat bering.\n2. Klaviaturalar ro'yxatida Gapir'ni yoqing.\n"
                + "3. Yozmoqchi bo'lgan joyda klaviatura sifatida Gapir'ni tanlang.");
        box.addView(text);

        Button mic = new Button(this);
        mic.setText("1. Mikrofonga ruxsat berish");
        mic.setOnClickListener(v ->
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1));
        box.addView(mic);

        Button enable = new Button(this);
        enable.setText("2. Klaviaturani yoqish");
        enable.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        box.addView(enable);

        Button pick = new Button(this);
        pick.setText("3. Klaviaturani tanlash");
        pick.setOnClickListener(v ->
                getSystemService(InputMethodManager.class).showInputMethodPicker());
        box.addView(pick);

        setContentView(box);
    }
}
