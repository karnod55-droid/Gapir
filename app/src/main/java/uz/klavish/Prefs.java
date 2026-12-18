package uz.klavish;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    private Prefs() { }

    static final String[] LANG_IDS = {"uzl", "uzc", "ru", "en"};
    static final String[] LANG_NAMES = {"O\u02BBzbekcha", "\u040E\u0437\u0431\u0435\u043A\u0447\u0430", "\u0420\u0443\u0441\u0441\u043A\u0438\u0439", "English"};
    static final String[] LANG_KEYS = {"lang_uzl", "lang_uzc", "lang_ru", "lang_en"};

    static SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("klavish", Context.MODE_PRIVATE);
    }

    private static int i(Context c, String k, int d) { return sp(c).getInt(k, d); }

    private static boolean b(Context c, String k, boolean d) { return sp(c).getBoolean(k, d); }

    private static void put(Context c, String k, int v) { sp(c).edit().putInt(k, v).apply(); }

    private static void put(Context c, String k, boolean v) { sp(c).edit().putBoolean(k, v).apply(); }

    /** Hamma sozlamalarning qisqa izi: o'zgarsa klaviatura qayta quriladi. */
    static String signature(Context c) { return sp(c).getAll().toString(); }

    static int theme(Context c) { return i(c, "theme", 0); }
    static void setTheme(Context c, int t) { put(c, "theme", t); }

    static int lang(Context c) { return i(c, "lang", 0); }
    static void setLang(Context c, int l) { put(c, "lang", l); }

    static boolean langOn(Context c, int idx) { return b(c, "on_" + LANG_IDS[idx], true); }
    static void setLangOn(Context c, int idx, boolean on) { put(c, "on_" + LANG_IDS[idx], on); }

    static int langCount(Context c) {
        int n = 0;
        for (int k = 0; k < LANG_IDS.length; k++) if (langOn(c, k)) n++;
        return n;
    }

    static boolean vib(Context c) { return b(c, "vib", true); }
    static void setVib(Context c, boolean v) { put(c, "vib", v); }

    static int vibStrength(Context c) { return i(c, "vibStr", 5); }
    static void setVibStrength(Context c, int v) { put(c, "vibStr", v); }

    static boolean sound(Context c) { return b(c, "sound", false); }
    static void setSound(Context c, boolean v) { put(c, "sound", v); }

    static int soundVol(Context c) { return i(c, "soundVol", 50); }
    static void setSoundVol(Context c, int v) { put(c, "soundVol", v); }

    static int keySize(Context c) { return i(c, "keySize", 115); }
    static void setKeySize(Context c, int v) { put(c, "keySize", v); }

    static int height(Context c) { return i(c, "height", 100); }
    static void setHeight(Context c, int v) { put(c, "height", v); }

    static boolean numRow(Context c) { return b(c, "numRow", true); }
    static void setNumRow(Context c, boolean v) { put(c, "numRow", v); }

    static boolean preview(Context c) { return b(c, "preview", true); }
    static void setPreview(Context c, boolean v) { put(c, "preview", v); }

    static boolean autoCap(Context c) { return b(c, "autoCap", true); }
    static void setAutoCap(Context c, boolean v) { put(c, "autoCap", v); }

    static boolean dblSpace(Context c) { return b(c, "dblSpace", true); }
    static void setDblSpace(Context c, boolean v) { put(c, "dblSpace", v); }

    static boolean spaceSwipe(Context c) { return b(c, "spaceSwipe", true); }
    static void setSpaceSwipe(Context c, boolean v) { put(c, "spaceSwipe", v); }

    static boolean clipOn(Context c) { return b(c, "clipOn", true); }
    static void setClipOn(Context c, boolean v) { put(c, "clipOn", v); }

    static int longDelay(Context c) { return i(c, "longDelay", 350); }
    static void setLongDelay(Context c, int v) { put(c, "longDelay", v); }

    /** Ovozli yozish tili: -1 = klaviatura tiliga ergashadi, 0..3 = LANG_IDS indeksi. */
    static int voiceLang(Context c) { return i(c, "voiceLang", -1); }
    static void setVoiceLang(Context c, int v) { put(c, "voiceLang", v); }
    static boolean beep(Context c) { return b(c, "beep", true); }
    static void setBeep(Context c, boolean v) { put(c, "beep", v); }

    static boolean dialect(Context c) { return b(c, "dialect", false); }
    static void setDialect(Context c, boolean v) { put(c, "dialect", v); }
    static boolean dialectProg(Context c) { return b(c, "dialectProg", true); }
    static void setDialectProg(Context c, boolean v) { put(c, "dialectProg", v); }
    static boolean dialectPron(Context c) { return b(c, "dialectPron", true); }
    static void setDialectPron(Context c, boolean v) { put(c, "dialectPron", v); }
    static boolean dialectWords(Context c) { return b(c, "dialectWords", true); }
    static void setDialectWords(Context c, boolean v) { put(c, "dialectWords", v); }
    static String dialectCustom(Context c) { return sp(c).getString("dialectCustom", ""); }
    static void setDialectCustom(Context c, String v) { sp(c).edit().putString("dialectCustom", v).apply(); }

    static boolean mic(Context c) { return b(c, "mic", true); }
    static void setMic(Context c, boolean v) { put(c, "mic", v); }

    static boolean spaceBefore(Context c) { return b(c, "spaceBefore", true); }
    static void setSpaceBefore(Context c, boolean v) { put(c, "spaceBefore", v); }

    /** 0 tizim, 1 inglizcha, 2 o'zbekcha, 3 ruscha */
    static int uiLang(Context c) { return i(c, "uiLang", 0); }
    static void setUiLang(Context c, int v) { put(c, "uiLang", v); }
}
