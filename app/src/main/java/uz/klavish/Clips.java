package uz.klavish;

import android.content.Context;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;

/** Bufer tarixi: faqat shu telefonda saqlanadi. */
final class Clips {
    private Clips() { }

    private static final int MAX = 20;

    private static android.content.SharedPreferences sp(Context c) {
        return c.getApplicationContext().getSharedPreferences("klavish_clips", Context.MODE_PRIVATE);
    }

    static List<String> list(Context c) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(sp(c).getString("items", "[]"));
            for (int i = 0; i < a.length(); i++) out.add(a.getString(i));
        } catch (Exception ignored) { }
        return out;
    }

    private static void save(Context c, List<String> items) {
        JSONArray a = new JSONArray();
        for (String s : items) a.put(s);
        sp(c).edit().putString("items", a.toString()).apply();
    }

    static void add(Context c, String text) {
        List<String> items = list(c);
        items.remove(text);
        items.add(0, text);
        while (items.size() > MAX) items.remove(items.size() - 1);
        save(c, items);
    }

    static void clear(Context c) { save(c, new ArrayList<>()); }
}
