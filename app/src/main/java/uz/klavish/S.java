package uz.klavish;

import android.content.Context;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Ilova matnlari: 0 inglizcha, 1 o'zbekcha, 2 ruscha. Tizim tiliga qarab tanlanadi. */
final class S {
    private S() { }

    private static final Map<String, String[]> M = new HashMap<>();

    private static void a(String k, String en, String uz, String ru) {
        M.put(k, new String[]{en, uz, ru});
    }

    static {
        // klaviatura
        a("listening", "Listening\u2026", "Eshitilmoqda\u2026", "\u0421\u043B\u0443\u0448\u0430\u044E\u2026");
        a("working", "Typing\u2026", "Yozilmoqda\u2026", "\u041F\u0435\u0447\u0430\u0442\u0430\u044E\u2026");
        a("nospeech", "No speech heard", "Ovoz eshitilmadi", "\u0420\u0435\u0447\u044C \u043D\u0435 \u0441\u043B\u044B\u0448\u043D\u0430");
        a("micfail", "Could not open the microphone", "Mikrofon ochilmadi", "\u041D\u0435 \u0443\u0434\u0430\u043B\u043E\u0441\u044C \u043E\u0442\u043A\u0440\u044B\u0442\u044C \u043C\u0438\u043A\u0440\u043E\u0444\u043E\u043D");
        a("micperm", "Allow microphone access first", "Avval mikrofonga ruxsat bering", "\u0421\u043D\u0430\u0447\u0430\u043B\u0430 \u0440\u0430\u0437\u0440\u0435\u0448\u0438\u0442\u0435 \u0434\u043E\u0441\u0442\u0443\u043F \u043A \u043C\u0438\u043A\u0440\u043E\u0444\u043E\u043D\u0443");
        a("err", "Error", "Xatolik", "\u041E\u0448\u0438\u0431\u043A\u0430");
        a("voice", "Voice typing", "Ovozli yozish", "\u0413\u043E\u043B\u043E\u0441\u043E\u0432\u043E\u0439 \u0432\u0432\u043E\u0434");
        a("stop", "Stop", "To'xtatish", "\u041E\u0441\u0442\u0430\u043D\u043E\u0432\u0438\u0442\u044C");
        a("shift", "Shift", "Katta harf", "\u0420\u0435\u0433\u0438\u0441\u0442\u0440");
        a("delete", "Delete", "O'chirish", "\u0423\u0434\u0430\u043B\u0438\u0442\u044C");
        a("enter", "Enter", "Enter", "\u0412\u0432\u043E\u0434");
        a("switchlang", "Switch language", "Tilni almashtirish", "\u0421\u043C\u0435\u043D\u0438\u0442\u044C \u044F\u0437\u044B\u043A");
        a("space", "Space", "Probel", "\u041F\u0440\u043E\u0431\u0435\u043B");
        a("emoji", "Emoji", "Emoji", "\u042D\u043C\u043E\u0434\u0437\u0438");
        a("clipboard", "Clipboard", "Bufer", "\u0411\u0443\u0444\u0435\u0440 \u043E\u0431\u043C\u0435\u043D\u0430");
        a("theme", "Theme", "Mavzu", "\u0422\u0435\u043C\u0430");
        a("settings", "Settings", "Sozlamalar", "\u041D\u0430\u0441\u0442\u0440\u043E\u0439\u043A\u0438");
        a("choosetheme", "Choose a theme", "Mavzu tanlang", "\u0412\u044B\u0431\u0435\u0440\u0438\u0442\u0435 \u0442\u0435\u043C\u0443");
        a("clipempty", "Copied text will appear here", "Nusxalangan matn shu yerda chiqadi", "\u0421\u043A\u043E\u043F\u0438\u0440\u043E\u0432\u0430\u043D\u043D\u044B\u0439 \u0442\u0435\u043A\u0441\u0442 \u043F\u043E\u044F\u0432\u0438\u0442\u0441\u044F \u0437\u0434\u0435\u0441\u044C");
        a("clipclear", "Clear all", "Hammasini tozalash", "\u041E\u0447\u0438\u0441\u0442\u0438\u0442\u044C \u0432\u0441\u0451");
        a("clippaste", "Paste", "Qo'yish", "\u0412\u0441\u0442\u0430\u0432\u0438\u0442\u044C");
        a("t0", "Dark", "Qorong'i", "\u0422\u0451\u043C\u043D\u0430\u044F");
        a("t1", "Light", "Yorug'", "\u0421\u0432\u0435\u0442\u043B\u0430\u044F");
        a("t2", "Blue", "Ko'k", "\u0421\u0438\u043D\u044F\u044F");
        a("t3", "Green", "Yashil", "\u0417\u0435\u043B\u0451\u043D\u0430\u044F");
        a("t4", "Purple", "Binafsha", "\u0424\u0438\u043E\u043B\u0435\u0442\u043E\u0432\u0430\u044F");
        a("t5", "Pink", "Pushti", "\u0420\u043E\u0437\u043E\u0432\u0430\u044F");
        a("t6", "Black", "Qora", "\u0427\u0451\u0440\u043D\u0430\u044F");
        a("lang_uzl", "Uzbek (Latin)", "O'zbekcha (lotin)", "\u0423\u0437\u0431\u0435\u043A\u0441\u043A\u0438\u0439 (\u043B\u0430\u0442\u0438\u043D\u0438\u0446\u0430)");
        a("lang_uzc", "Uzbek (Cyrillic)", "O'zbekcha (kirill)", "\u0423\u0437\u0431\u0435\u043A\u0441\u043A\u0438\u0439 (\u043A\u0438\u0440\u0438\u043B\u043B\u0438\u0446\u0430)");
        a("lang_ru", "Russian", "Ruscha", "\u0420\u0443\u0441\u0441\u043A\u0438\u0439");
        a("lang_en", "English", "Inglizcha", "\u0410\u043D\u0433\u043B\u0438\u0439\u0441\u043A\u0438\u0439");

        // sozlamalar ekrani
        a("back", "Back", "Orqaga", "\u041D\u0430\u0437\u0430\u0434");
        a("title", "Klavish settings", "Klavish sozlamalari", "\u041D\u0430\u0441\u0442\u0440\u043E\u0439\u043A\u0438 (Klavish)");
        a("setup_enable", "Enable Klavish keyboard", "Klavish klaviaturasini yoqing", "\u0412\u043A\u043B\u044E\u0447\u0438\u0442\u0435 \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440\u0443 Klavish");
        a("setup_enable_sub", "Turn on Klavish in the list of keyboards", "Klaviaturalar ro'yxatida Klavish'ni yoqing", "\u0412\u043A\u043B\u044E\u0447\u0438\u0442\u0435 Klavish \u0432 \u0441\u043F\u0438\u0441\u043A\u0435 \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440");
        a("setup_choose", "Choose Klavish", "Klavish'ni tanlang", "\u0412\u044B\u0431\u0435\u0440\u0438\u0442\u0435 Klavish");
        a("setup_choose_sub", "Make it the active keyboard", "Uni faol klaviatura qiling", "\u0421\u0434\u0435\u043B\u0430\u0439\u0442\u0435 \u0435\u0451 \u0430\u043A\u0442\u0438\u0432\u043D\u043E\u0439 \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440\u043E\u0439");
        a("setup_mic", "Allow the microphone", "Mikrofonga ruxsat bering", "\u0420\u0430\u0437\u0440\u0435\u0448\u0438\u0442\u0435 \u043C\u0438\u043A\u0440\u043E\u0444\u043E\u043D");
        a("setup_mic_sub", "Needed for voice typing", "Ovozli yozish uchun kerak", "\u041D\u0443\u0436\u043D\u043E \u0434\u043B\u044F \u0433\u043E\u043B\u043E\u0441\u043E\u0432\u043E\u0433\u043E \u0432\u0432\u043E\u0434\u0430");
        a("languages", "Languages", "Tillar", "\u042F\u0437\u044B\u043A\u0438");
        a("prefs", "Preferences", "Sozlamalar", "\u041D\u0430\u0441\u0442\u0440\u043E\u0439\u043A\u0438");
        a("privacy", "Privacy", "Maxfiylik", "\u041A\u043E\u043D\u0444\u0438\u0434\u0435\u043D\u0446\u0438\u0430\u043B\u044C\u043D\u043E\u0441\u0442\u044C");
        a("share", "Share Klavish", "Klavish'ni ulashish", "\u041F\u043E\u0434\u0435\u043B\u0438\u0442\u044C\u0441\u044F Klavish");
        a("about", "About", "Dastur haqida", "\u041E \u043F\u0440\u0438\u043B\u043E\u0436\u0435\u043D\u0438\u0438");
        a("developer", "Developer: karnod", "Dasturchi: karnod", "\u0420\u0430\u0437\u0440\u0430\u0431\u043E\u0442\u0447\u0438\u043A: karnod");
        a("dev_sub", "Telegram channel", "Telegram kanal", "\u041A\u0430\u043D\u0430\u043B \u0432 Telegram");
        a("source", "Source code", "Dastur kodi", "\u0418\u0441\u0445\u043E\u0434\u043D\u044B\u0439 \u043A\u043E\u0434");
        a("atleast1", "At least one language must stay on", "Kamida bitta til qolishi kerak", "\u0414\u043E\u043B\u0436\u0435\u043D \u043E\u0441\u0442\u0430\u0442\u044C\u0441\u044F \u0445\u043E\u0442\u044F \u0431\u044B \u043E\u0434\u0438\u043D \u044F\u0437\u044B\u043A");
        a("try", "Try typing here", "Shu yerda sinab ko'ring", "\u041F\u043E\u043F\u0440\u043E\u0431\u0443\u0439\u0442\u0435 \u0432\u0432\u0435\u0441\u0442\u0438 \u0437\u0434\u0435\u0441\u044C");

        a("p_feedback", "Key press", "Tugma bosilganda", "\u041D\u0430\u0436\u0430\u0442\u0438\u0435 \u043A\u043B\u0430\u0432\u0438\u0448");
        a("p_vib", "Vibration on key press", "Tebranish", "\u0412\u0438\u0431\u0440\u0430\u0446\u0438\u044F \u043F\u0440\u0438 \u043D\u0430\u0436\u0430\u0442\u0438\u0438");
        a("p_vibstr", "Vibration strength", "Tebranish kuchi", "\u0421\u0438\u043B\u0430 \u0432\u0438\u0431\u0440\u0430\u0446\u0438\u0438");
        a("p_sound", "Sound on key press", "Tugma tovushi", "\u0417\u0432\u0443\u043A \u043F\u0440\u0438 \u043D\u0430\u0436\u0430\u0442\u0438\u0438");
        a("p_vol", "Sound volume", "Tovush balandligi", "\u0413\u0440\u043E\u043C\u043A\u043E\u0441\u0442\u044C \u0437\u0432\u0443\u043A\u0430");
        a("p_layout", "Layout", "Ko'rinish", "\u0412\u043D\u0435\u0448\u043D\u0438\u0439 \u0432\u0438\u0434");
        a("p_keysize", "Key text size", "Harf o'lchami", "\u0420\u0430\u0437\u043C\u0435\u0440 \u0431\u0443\u043A\u0432");
        a("p_height", "Keyboard height", "Klaviatura balandligi", "\u0412\u044B\u0441\u043E\u0442\u0430 \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440\u044B");
        a("p_numrow", "Number row", "Raqamlar qatori", "\u0420\u044F\u0434 \u0446\u0438\u0444\u0440");
        a("p_preview", "Key preview", "Bosilgan harfni kattalashtirish", "\u0423\u0432\u0435\u043B\u0438\u0447\u0435\u043D\u0438\u0435 \u043F\u0440\u0438 \u043D\u0430\u0436\u0430\u0442\u0438\u0438");
        a("p_typing", "Typing", "Yozish", "\u0412\u0432\u043E\u0434 \u0442\u0435\u043A\u0441\u0442\u0430");
        a("p_autocap", "Auto-capitalization", "Avtomatik bosh harf", "\u0410\u0432\u0442\u043E\u043C\u0430\u0442\u0438\u0447\u0435\u0441\u043A\u0438\u0435 \u0437\u0430\u0433\u043B\u0430\u0432\u043D\u044B\u0435");
        a("p_dbl", "Double-space period", "Ikki probel = nuqta", "\u0422\u043E\u0447\u043A\u0430 \u043F\u043E \u0434\u0432\u043E\u0439\u043D\u043E\u043C\u0443 \u043F\u0440\u043E\u0431\u0435\u043B\u0443");
        a("p_swipe", "Swipe on space to move the cursor", "Probelni surib kursorni siljitish", "\u041F\u0435\u0440\u0435\u043C\u0435\u0449\u0435\u043D\u0438\u0435 \u043A\u0443\u0440\u0441\u043E\u0440\u0430 \u043F\u043E \u043F\u0440\u043E\u0431\u0435\u043B\u0443");
        a("p_clip", "Clipboard history", "Bufer tarixi", "\u0418\u0441\u0442\u043E\u0440\u0438\u044F \u0431\u0443\u0444\u0435\u0440\u0430");
        a("p_delay", "Long-press delay", "Uzoq bosish vaqti", "\u0417\u0430\u0434\u0435\u0440\u0436\u043A\u0430 \u0434\u043E\u043B\u0433\u043E\u0433\u043E \u043D\u0430\u0436\u0430\u0442\u0438\u044F");
        a("p_applang", "App language", "Ilova tili", "\u042F\u0437\u044B\u043A \u043F\u0440\u0438\u043B\u043E\u0436\u0435\u043D\u0438\u044F");
        a("p_auto", "System default", "Tizim tili", "\u041A\u0430\u043A \u0432 \u0441\u0438\u0441\u0442\u0435\u043C\u0435");

        a("v_mic", "Microphone button", "Mikrofon tugmasi", "\u041A\u043D\u043E\u043F\u043A\u0430 \u043C\u0438\u043A\u0440\u043E\u0444\u043E\u043D\u0430");
        a("v_mic_sub", "Show the voice typing button on the keyboard", "Klaviaturada ovozli yozish tugmasini ko'rsatish", "\u041F\u043E\u043A\u0430\u0437\u044B\u0432\u0430\u0442\u044C \u043A\u043D\u043E\u043F\u043A\u0443 \u0433\u043E\u043B\u043E\u0441\u043E\u0432\u043E\u0433\u043E \u0432\u0432\u043E\u0434\u0430");
        a("v_lang", "Dictation language", "Ovozli yozish tili", "\u042F\u0437\u044B\u043A \u0433\u043E\u043B\u043E\u0441\u043E\u0432\u043E\u0433\u043E \u0432\u0432\u043E\u0434\u0430");
        a("v_follow", "Same as keyboard language", "Klaviatura tili bilan bir xil", "\u041A\u0430\u043A \u044F\u0437\u044B\u043A \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440\u044B");
        a("d_on", "Tashkent dialect", "Toshkent shevasi", "Ташкентский диалект");
        a("d_on_sub", "Turn literary text into dialect (Uzbek only)", "Adabiy yozuvni sheva shakliga o'giradi (faqat o'zbekcha)", "Переводит литературный текст в диалект (только узбекский)");
        a("d_prog", "kelyapman \u2192 kevomman", "kelyapman \u2192 kevomman, ishlayapti \u2192 ishlavotti", "келяпман \u2192 кевомман");
        a("d_pron", "men/sen \u2192 man/san", "men/sen \u2192 man/san (menga \u2192 manga)", "мен/сен \u2192 ман/сан");
        a("d_words", "Ready-made words (qanday \u2192 qanaqa)", "Tayyor so'zlar (qanday \u2192 qanaqa, shunday \u2192 shunaqa)", "Готовые слова (qanday \u2192 qanaqa)");
        a("d_custom", "My own words", "Qo'shimcha so'zlar", "Свои слова");
        a("d_custom_sub", "One per line: literary=dialect", "Har qatorda bittadan: adabiy=sheva", "По одному в строке: литературное=диалект");
        a("d_hint", "For example:\nkeldi=keldi\nnima=nema", "Masalan:\nqanday=qanaqa\nbo'ladi=bo'vadi", "Например:\nqanday=qanaqa");
        a("ok", "Save", "Saqlash", "Сохранить");
        a("v_beep", "Start and end sound", "Boshlanish va tugash signali", "\u0417\u0432\u0443\u043A \u043D\u0430\u0447\u0430\u043B\u0430 \u0438 \u043A\u043E\u043D\u0446\u0430");
        a("v_beep_sub", "Short beep when the mic starts and stops", "Mikrofon yoqilganda va o'chganda qisqa signal", "\u041A\u043E\u0440\u043E\u0442\u043A\u0438\u0439 \u0441\u0438\u0433\u043D\u0430\u043B \u043F\u0440\u0438 \u0432\u043A\u043B\u044E\u0447\u0435\u043D\u0438\u0438 \u0438 \u043E\u0441\u0442\u0430\u043D\u043E\u0432\u043A\u0435");
        a("v_space", "Space before dictated text", "Gapirilgan matn oldidan probel", "\u041F\u0440\u043E\u0431\u0435\u043B \u043F\u0435\u0440\u0435\u0434 \u043D\u0430\u0434\u0438\u043A\u0442\u043E\u0432\u0430\u043D\u043D\u044B\u043C \u0442\u0435\u043A\u0441\u0442\u043E\u043C");
        a("v_langs", "Voice typing languages", "Ovozli yozish tillari", "\u042F\u0437\u044B\u043A\u0438 \u0433\u043E\u043B\u043E\u0441\u043E\u0432\u043E\u0433\u043E \u0432\u0432\u043E\u0434\u0430");
        a("v_langs_sub", "Uzbek (Latin, Cyrillic), Russian, English. Works on the device, no internet needed.",
                "O'zbekcha (lotin, kirill), ruscha, inglizcha. Internetsiz, telefonning o'zida ishlaydi.",
                "\u0423\u0437\u0431\u0435\u043A\u0441\u043A\u0438\u0439 (\u043B\u0430\u0442\u0438\u043D\u0438\u0446\u0430, \u043A\u0438\u0440\u0438\u043B\u043B\u0438\u0446\u0430), \u0440\u0443\u0441\u0441\u043A\u0438\u0439, \u0430\u043D\u0433\u043B\u0438\u0439\u0441\u043A\u0438\u0439. \u0420\u0430\u0431\u043E\u0442\u0430\u0435\u0442 \u043D\u0430 \u0443\u0441\u0442\u0440\u043E\u0439\u0441\u0442\u0432\u0435, \u0431\u0435\u0437 \u0438\u043D\u0442\u0435\u0440\u043D\u0435\u0442\u0430.");
        a("v_howto", "How to use", "Qanday ishlatiladi", "\u041A\u0430\u043A \u043F\u043E\u043B\u044C\u0437\u043E\u0432\u0430\u0442\u044C\u0441\u044F");
        a("v_howto_sub", "Tap the mic, speak, tap again. Or hold it while you speak. The language follows the keyboard language.",
                "Mikrofonni bosing, gapiring, yana bosing. Yoki ushlab turib gapiring. Til klaviatura tiliga qarab tanlanadi.",
                "\u041D\u0430\u0436\u043C\u0438\u0442\u0435 \u043C\u0438\u043A\u0440\u043E\u0444\u043E\u043D, \u0433\u043E\u0432\u043E\u0440\u0438\u0442\u0435, \u043D\u0430\u0436\u043C\u0438\u0442\u0435 \u0441\u043D\u043E\u0432\u0430. \u0418\u043B\u0438 \u0443\u0434\u0435\u0440\u0436\u0438\u0432\u0430\u0439\u0442\u0435 \u0432\u043E \u0432\u0440\u0435\u043C\u044F \u0440\u0435\u0447\u0438. \u042F\u0437\u044B\u043A \u0441\u043E\u0432\u043F\u0430\u0434\u0430\u0435\u0442 \u0441 \u044F\u0437\u044B\u043A\u043E\u043C \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440\u044B.");
        a("privacy_text",
                "Klavish does not send anything over the internet. Your voice is recorded only while the microphone button is active, recognised on the device and deleted right away. The clipboard history is stored only on this device and can be cleared at any time.",
                "Klavish internetga hech narsa yubormaydi. Ovoz faqat mikrofon tugmasi faol bo'lganda yoziladi, telefonning o'zida matnga aylantiriladi va darhol o'chiriladi. Bufer tarixi faqat shu telefonda saqlanadi va istalgan vaqtda tozalanadi.",
                "Klavish \u043D\u0438\u0447\u0435\u0433\u043E \u043D\u0435 \u043E\u0442\u043F\u0440\u0430\u0432\u043B\u044F\u0435\u0442 \u0432 \u0438\u043D\u0442\u0435\u0440\u043D\u0435\u0442. \u0413\u043E\u043B\u043E\u0441 \u0437\u0430\u043F\u0438\u0441\u044B\u0432\u0430\u0435\u0442\u0441\u044F \u0442\u043E\u043B\u044C\u043A\u043E \u043F\u043E\u043A\u0430 \u043A\u043D\u043E\u043F\u043A\u0430 \u043C\u0438\u043A\u0440\u043E\u0444\u043E\u043D\u0430 \u0430\u043A\u0442\u0438\u0432\u043D\u0430, \u0440\u0430\u0441\u043F\u043E\u0437\u043D\u0430\u0451\u0442\u0441\u044F \u043D\u0430 \u0443\u0441\u0442\u0440\u043E\u0439\u0441\u0442\u0432\u0435 \u0438 \u0441\u0440\u0430\u0437\u0443 \u0443\u0434\u0430\u043B\u044F\u0435\u0442\u0441\u044F. \u0418\u0441\u0442\u043E\u0440\u0438\u044F \u0431\u0443\u0444\u0435\u0440\u0430 \u0445\u0440\u0430\u043D\u0438\u0442\u0441\u044F \u0442\u043E\u043B\u044C\u043A\u043E \u043D\u0430 \u044D\u0442\u043E\u043C \u0443\u0441\u0442\u0440\u043E\u0439\u0441\u0442\u0432\u0435 \u0438 \u043C\u043E\u0436\u0435\u0442 \u0431\u044B\u0442\u044C \u043E\u0447\u0438\u0449\u0435\u043D\u0430 \u0432 \u043B\u044E\u0431\u043E\u0435 \u0432\u0440\u0435\u043C\u044F.");
        a("license", "Voice recognition uses the TinyASR engine and models (GPL-3.0).",
                "Ovozli yozish TinyASR dvigateli va modellari bilan ishlaydi (GPL-3.0).",
                "\u0413\u043E\u043B\u043E\u0441\u043E\u0432\u043E\u0439 \u0432\u0432\u043E\u0434 \u0440\u0430\u0431\u043E\u0442\u0430\u0435\u0442 \u043D\u0430 \u0434\u0432\u0438\u0436\u043A\u0435 \u0438 \u043C\u043E\u0434\u0435\u043B\u044F\u0445 TinyASR (GPL-3.0).");
        a("share_text", "Klavish: keyboard for Uzbek, Russian and English with offline voice typing",
                "Klavish: o'zbekcha, ruscha va inglizcha klaviatura, internetsiz ovozli yozish bilan",
                "Klavish: \u043A\u043B\u0430\u0432\u0438\u0430\u0442\u0443\u0440\u0430 \u0434\u043B\u044F \u0443\u0437\u0431\u0435\u043A\u0441\u043A\u043E\u0433\u043E, \u0440\u0443\u0441\u0441\u043A\u043E\u0433\u043E \u0438 \u0430\u043D\u0433\u043B\u0438\u0439\u0441\u043A\u043E\u0433\u043E \u0441 \u043E\u0444\u043B\u0430\u0439\u043D-\u0433\u043E\u043B\u043E\u0441\u043E\u0432\u044B\u043C \u0432\u0432\u043E\u0434\u043E\u043C");
        a("version", "Version", "Versiya", "\u0412\u0435\u0440\u0441\u0438\u044F");
        a("on", "On", "Yoqilgan", "\u0412\u043A\u043B\u044E\u0447\u0435\u043D\u043E");
        a("off", "Off", "O'chirilgan", "\u0412\u044B\u043A\u043B\u044E\u0447\u0435\u043D\u043E");
    }

    static int idx(Context c) {
        int p = Prefs.uiLang(c);
        if (p == 1) return 0;
        if (p == 2) return 1;
        if (p == 3) return 2;
        String l = Locale.getDefault().getLanguage();
        if (l.equals("uz")) return 1;
        if (l.equals("ru")) return 2;
        return 0;
    }

    static String g(Context c, String key) {
        String[] v = M.get(key);
        return v == null ? key : v[idx(c)];
    }
}
