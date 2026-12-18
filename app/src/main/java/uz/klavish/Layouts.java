package uz.klavish;

final class Layouts {
    private Layouts() { }

    // 0 - o'zbek lotin, 1 - o'zbek kirill, 2 - rus, 3 - ingliz
    static final String[][] ROWS = {
            {"q w e r t y u i o p", "a s d f g h j k l", "z x c v b n m"},
            {"\u0439 \u0446 \u0443 \u043A \u0435 \u043D \u0433 \u0448 \u045E \u0437 \u0445",
                    "\u0444 \u049B \u0432 \u0430 \u043F \u0440 \u043E \u043B \u0434 \u0436 \u044D",
                    "\u044F \u0447 \u0441 \u043C \u0438 \u0442 \u044A \u0431 \u044E"},
            {"\u0439 \u0446 \u0443 \u043A \u0435 \u043D \u0433 \u0448 \u0449 \u0437 \u0445 \u044A",
                    "\u0444 \u044B \u0432 \u0430 \u043F \u0440 \u043E \u043B \u0434 \u0436 \u044D",
                    "\u044F \u0447 \u0441 \u043C \u0438 \u0442 \u044C \u0431 \u044E"},
            {"q w e r t y u i o p", "a s d f g h j k l", "z x c v b n m"},
    };

    // Ovozli yozish: model fayli va til kodi
    static final String[] ASR_MODEL = {"uz.tzf", "uz.tzf", "en-ru-uk.tzf", "en-ru-uk.tzf"};
    static final String[] ASR = {"uz-Latn", "uz-Cyrl", "ru", "en"};

    // Gboard tartibida
    static final String[] SYM1 = {
            "@ # $ _ & - + ( ) /",
            "* \" ' : ; ! ?"};
    static final String[] SYM2 = {
            "~ ` | \u2022 \u221A \u03C0 \u00F7 \u00D7 \u00B6 \u2206",
            "\u00A3 \u00A2 \u20AC \u00A5 ^ \u00B0 = { } \\",
            "% \u00A9 \u00AE \u2122 \u2713 [ ]"};

    static String[] alts(int lang, String ch) {
        switch (lang) {
            case 0:
                if (ch.equals("o")) return new String[]{"o\u02BB"};
                if (ch.equals("g")) return new String[]{"g\u02BB"};
                break;
            case 1:
                if (ch.equals("\u0435")) return new String[]{"\u0451"};
                if (ch.equals("\u0445")) return new String[]{"\u04B3"};
                if (ch.equals("\u044A")) return new String[]{"\u044C"};
                if (ch.equals("\u0433")) return new String[]{"\u0493"};
                if (ch.equals("\u0448")) return new String[]{"\u0449"};
                if (ch.equals("\u0438")) return new String[]{"\u044B"};
                break;
            case 2:
                if (ch.equals("\u0435")) return new String[]{"\u0451"};
                break;
            default:
                break;
        }
        return null;
    }

    static String[] symAlts(String ch) {
        switch (ch) {
            case "$": return new String[]{"\u20AC", "\u00A3", "\u00A5", "\u20BD", "\u00A2"};
            case "-": return new String[]{"_", "\u2013", "\u2014", "\u2022"};
            case "'": return new String[]{"\u02BB", "\u02BC", "\u2018", "\u2019"};
            case "\"": return new String[]{"\u201C", "\u201D", "\u00AB", "\u00BB", "\u201E"};
            case "(": return new String[]{"[", "{", "<"};
            case ")": return new String[]{"]", "}", ">"};
            case "+": return new String[]{"\u00B1"};
            case "*": return new String[]{"\u2020", "\u2021", "\u2605"};
            case "!": return new String[]{"\u00A1"};
            case "?": return new String[]{"\u00BF"};
            case "/": return new String[]{"\\"};
            case "&": return new String[]{"\u00A7"};
            case ":": return new String[]{"\u2026"};
            case "=": return new String[]{"\u2248", "\u2260", "\u2264", "\u2265"};
            case "%": return new String[]{"\u2030"};
            default: return null;
        }
    }

    static String[] punct(int lang) {
        if (lang == 0) {
            return new String[]{",", "?", "!", ":", ";", "-", "'", "\u02BB", "\u02BC", "\""};
        }
        return new String[]{",", "?", "!", ":", ";", "-", "'", "\"", "(", ")"};
    }
}
