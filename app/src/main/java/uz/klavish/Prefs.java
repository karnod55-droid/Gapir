package uz.klavish;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    private Prefs() { }

    static final String[] LANG_IDS = {"uzl", "uzc", "ru", "en"};
    static final String[] LANG_NAMES = {"O\u02BBzbekcha", "\u040E\u0437\u0431\u0435\u043A\u0447\u0430", "\u0420\u0443\u0441\u0441\u043A\u0438\u0439", "English"};

    private static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("klavish", Context.MODE_PRIVATE);
    }

    static int theme(Context c) { return sp(c).getInt("theme", 0); }

    static void setTheme(Context c, int t) { sp(c).edit().putInt("theme", t).apply(); }

    static int lang(Context c) { return sp(c).getInt("lang", 0); }

    static void setLang(Context c, int l) { sp(c).edit().putInt("lang", l).apply(); }

    static boolean langOn(Context c, int i) { return sp(c).getBoolean("on_" + LANG_IDS[i], true); }

    static void setLangOn(Context c, int i, boolean on) {
        sp(c).edit().putBoolean("on_" + LANG_IDS[i], on).apply();
    }

    static int langMask(Context c) {
        int m = 0;
        for (int i = 0; i < LANG_IDS.length; i++) if (langOn(c, i)) m |= 1 << i;
        return m;
    }

    static boolean haptic(Context c) { return sp(c).getBoolean("haptic", true); }

    static void setHaptic(Context c, boolean v) { sp(c).edit().putBoolean("haptic", v).apply(); }
}
