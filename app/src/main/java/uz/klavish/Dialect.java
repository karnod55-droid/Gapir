package uz.klavish;

import android.content.Context;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Adabiy tilda chiqqan matnni sheva (Toshkent) shakliga o'giradi.
 * Model faqat adabiy yozuvni biladi, shuning uchun bu qoidalar matn chiqqandan keyin ishlaydi.
 */
final class Dialect {
    private Dialect() { }

    private static final String V_LAT = "aeiouo\u02BB\u02BC'";
    private static final String V_CYR = "\u0430\u0435\u0438\u043E\u0443\u045E\u044D\u044F\u044E";

    // kelyapman -> kevomman, ishlayapti -> ishlavotti
    private static Pattern progLat() { return Pattern.compile(
            "(?i)\\b([\\p{L}\u02BB\u02BC']*?)(l?)yap(man|san|ti|miz|sizlar|siz|tilar)\\b"); }
    private static Pattern progCyr() { return Pattern.compile(
            "(?i)\\b(\\p{L}*?)(\u043B?)\u044F\u043F(\u043C\u0430\u043D|\u0441\u0430\u043D|\u0442\u0438|\u043C\u0438\u0437|\u0441\u0438\u0437\u043B\u0430\u0440|\u0441\u0438\u0437|\u0442\u0438\u043B\u0430\u0440)\\b"); }

    static String apply(Context c, String s, String code) {
        try {
            return applyUnsafe(c, s, code);
        } catch (Throwable t) {
            return s;
        }
    }

    private static String applyUnsafe(Context c, String s, String code) {
        if (s == null || s.isEmpty() || !Prefs.dialect(c)) return s;
        boolean cyr = code.equals("uz-Cyrl");
        if (!code.startsWith("uz")) return s;
        if (Prefs.dialectProg(c)) s = progressive(s, cyr);
        if (Prefs.dialectPron(c)) s = pronouns(s, cyr);
        if (Prefs.dialectWords(c)) s = custom(s, cyr ? WORDS_CYR : WORDS_LAT);
        s = custom(s, Prefs.dialectCustom(c));
        return s;
    }

    /** Tayyor so'zlar: adabiy=sheva. Sodda boshlang'ich ro'yxat, kengaytirish mumkin. */
    private static final String WORDS = "qanday=qanaqa\nshunday=shunaqa\nbunday=bunaqa\nunday=unaqa\n"
            + "bo'ladi=bo'vadi\nkerak=kere\nnimadir=nimadur\nyaxshi=yahshi\nmenimcha=manimcha\nsenimcha=sanimcha";
    private static final String WORDS_LAT = WORDS.replace("'", "\u02BB").replace("\u02BB", "'");
    private static final String WORDS_CYR = toCyr(WORDS);

    /** Lotin yozuvidagi ro'yxatni kirillga o'giradi (faqat shu ro'yxat uchun). */
    private static String toCyr(String lat) {
        String[][] m = {{"o'", "\u045E"}, {"g'", "\u0493"}, {"sh", "\u0448"}, {"ch", "\u0447"}, {"ya", "\u044F"},
                {"yu", "\u044E"}, {"a", "\u0430"}, {"b", "\u0431"}, {"d", "\u0434"}, {"e", "\u0435"}, {"f", "\u0444"},
                {"g", "\u0433"}, {"h", "\u04B3"}, {"i", "\u0438"}, {"j", "\u0436"}, {"k", "\u043A"}, {"l", "\u043B"},
                {"m", "\u043C"}, {"n", "\u043D"}, {"o", "\u043E"}, {"p", "\u043F"}, {"q", "\u049B"}, {"r", "\u0440"},
                {"s", "\u0441"}, {"t", "\u0442"}, {"u", "\u0443"}, {"v", "\u0432"}, {"x", "\u0445"}, {"y", "\u0439"},
                {"z", "\u0437"}};
        StringBuilder out = new StringBuilder();
        int i = 0;
        outer:
        while (i < lat.length()) {
            for (String[] r : m) {
                if (lat.startsWith(r[0], i)) {
                    out.append(r[1]);
                    i += r[0].length();
                    continue outer;
                }
            }
            out.append(lat.charAt(i++));
        }
        return out.toString();
    }

    private static boolean isVowel(char ch, boolean cyr) {
        return (cyr ? V_CYR : V_LAT).indexOf(Character.toLowerCase(ch)) >= 0;
    }

    private static String progressive(String s, boolean cyr) {
        Matcher m = (cyr ? progCyr() : progLat()).matcher(s);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String stem = m.group(1), l = m.group(2), end = m.group(3).toLowerCase();
            boolean dropL = !l.isEmpty() && !stem.isEmpty() && isVowel(stem.charAt(stem.length() - 1), cyr);
            String keepL = dropL ? "" : l;
            String vo = cyr ? "\u0432\u043E" : "vo";
            String e2 = end.substring(0, 1) + end;
            // man->mman, san->ssan, ti->tti, miz->mmiz, siz->ssiz, tilar->ttilar
            String res = stem + keepL + vo + e2;
            if (Character.isUpperCase(m.group(0).charAt(0))) res = cap(res);
            m.appendReplacement(out, Matcher.quoteReplacement(res));
        }
        m.appendTail(out);
        return out.toString();
    }

    private static final String[][] PRON_LAT = {
            {"mening", "manim"}, {"sening", "sanim"}, {"menga", "manga"}, {"senga", "sanga"},
            {"mendan", "mandan"}, {"sendan", "sandan"}, {"men", "man"}, {"sen", "san"}};
    private static final String[][] PRON_CYR = {
            {"\u043C\u0435\u043D\u0438\u043D\u0433", "\u043C\u0430\u043D\u0438\u043C"}, {"\u0441\u0435\u043D\u0438\u043D\u0433", "\u0441\u0430\u043D\u0438\u043C"},
            {"\u043C\u0435\u043D\u0433\u0430", "\u043C\u0430\u043D\u0433\u0430"}, {"\u0441\u0435\u043D\u0433\u0430", "\u0441\u0430\u043D\u0433\u0430"},
            {"\u043C\u0435\u043D\u0434\u0430\u043D", "\u043C\u0430\u043D\u0434\u0430\u043D"}, {"\u0441\u0435\u043D\u0434\u0430\u043D", "\u0441\u0430\u043D\u0434\u0430\u043D"},
            {"\u043C\u0435\u043D", "\u043C\u0430\u043D"}, {"\u0441\u0435\u043D", "\u0441\u0430\u043D"}};

    private static String pronouns(String s, boolean cyr) {
        for (String[] p : cyr ? PRON_CYR : PRON_LAT) s = word(s, p[0], p[1]);
        return s;
    }

    /** "adabiy=sheva" qatorlari, har biri alohida so'z sifatida almashtiriladi. */
    private static String custom(String s, String list) {
        if (list == null) return s;
        for (String line : list.split("\n")) {
            int i = line.indexOf('=');
            if (i <= 0) continue;
            String from = line.substring(0, i).trim(), to = line.substring(i + 1).trim();
            if (!from.isEmpty()) s = word(s, from, to);
        }
        return s;
    }

    private static String word(String s, String from, String to) {
        Matcher m = Pattern.compile("(?i)(?<![\\p{L}\u02BB\u02BC'])" + Pattern.quote(from) + "(?![\\p{L}\u02BB\u02BC'])").matcher(s);
        StringBuffer out = new StringBuffer();
        while (m.find()) {
            String r = Character.isUpperCase(m.group().charAt(0)) ? cap(to) : to;
            m.appendReplacement(out, Matcher.quoteReplacement(r));
        }
        m.appendTail(out);
        return out.toString();
    }

    private static String cap(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
