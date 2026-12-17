package uz.klavish;

import android.graphics.Color;

final class Theme {
    final String name;
    final int bg, key, special, accent, text, accentOn;
    final boolean light;

    Theme(String name, int bg, int key, int special, int accent, int text, boolean light) {
        this.name = name;
        this.bg = bg;
        this.key = key;
        this.special = special;
        this.accent = accent;
        this.text = text;
        this.light = light;
        this.accentOn = lum(accent) > 0.55f ? 0xFF101820 : 0xFFFFFFFF;
    }

    static float lum(int c) {
        return (0.299f * Color.red(c) + 0.587f * Color.green(c) + 0.114f * Color.blue(c)) / 255f;
    }

    static int mix(int a, int b, float t) {
        return Color.rgb(
                Math.round(Color.red(a) * (1 - t) + Color.red(b) * t),
                Math.round(Color.green(a) * (1 - t) + Color.green(b) * t),
                Math.round(Color.blue(a) * (1 - t) + Color.blue(b) * t));
    }

    int pressed(int c) {
        return light ? mix(c, Color.BLACK, 0.14f) : mix(c, Color.WHITE, 0.22f);
    }

    static final Theme[] ALL = {
            new Theme("Qorong'i", 0xFF263238, 0xFF3E4A52, 0xFF323F46, 0xFF6FB1A9, 0xFFE0E6E9, false),
            new Theme("Yorug'", 0xFFE8EAED, 0xFFFFFFFF, 0xFFD3D6DB, 0xFF1A73E8, 0xFF202124, true),
            new Theme("Ko'k", 0xFF1E3A5F, 0xFF2C5282, 0xFF244A75, 0xFF63B3ED, 0xFFFFFFFF, false),
            new Theme("Yashil", 0xFF1B3B2F, 0xFF2A5444, 0xFF234638, 0xFF81C784, 0xFFFFFFFF, false),
            new Theme("Binafsha", 0xFF2D1B4E, 0xFF43296F, 0xFF35205A, 0xFFB39DDB, 0xFFFFFFFF, false),
            new Theme("Pushti", 0xFFFCE4EC, 0xFFFFFFFF, 0xFFF3C6D3, 0xFFD81B60, 0xFF3E2230, true),
            new Theme("Qora", 0xFF000000, 0xFF1C1C1E, 0xFF111113, 0xFF8AB4F8, 0xFFFFFFFF, false),
    };
}
