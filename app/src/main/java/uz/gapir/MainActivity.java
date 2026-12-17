package uz.gapir;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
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
                + "\n\n1. Mikrofonga ruxsat bering.\n2. Maxsus imkoniyatlardan \"Gapir\"ni yoqing.");
        box.addView(text);

        Button mic = new Button(this);
        mic.setText("1. Mikrofonga ruxsat berish");
        mic.setOnClickListener(v ->
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1));
        box.addView(mic);

        Button access = new Button(this);
        access.setText("2. Maxsus imkoniyatlarni ochish");
        access.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        box.addView(access);

        setContentView(box);
    }
}
