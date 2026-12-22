package com.sopm.improvememory;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Local test statistics, stored as JSON in SharedPreferences. */
public class StatsRepo {

    private static final String PREFS = "improve_memory_stats";
    private static final String KEY = "entries";
    private static final int MAX_ENTRIES = 500;

    public static class Entry {
        public long time;
        public String type = "";
        public String kind = "";
        public int total;
        public int correct;
        public int mistakes;
        public int seconds;
        public boolean failed;

        public int accuracy() {
            return total > 0 ? Math.round(correct * 100f / total) : 0;
        }
    }

    public static void add(Context context, Session s) {
        if (s == null || s.elements == null) {
            return;
        }
        int correct = s.correctCount();
        Entry e = new Entry();
        e.time = System.currentTimeMillis();
        e.type = s.type.label();
        e.kind = s.type == TestType.CARDS ? "Cards" : s.kind.label();
        e.total = s.elements.size();
        e.correct = correct;
        e.mistakes = e.total - correct;
        e.seconds = s.elapsedSeconds();
        e.failed = s.failed;

        List<Entry> all = entries(context);
        all.add(0, e);
        while (all.size() > MAX_ENTRIES) {
            all.remove(all.size() - 1);
        }
        save(context, all);
    }

    public static List<Entry> entries(Context context) {
        List<Entry> out = new ArrayList<>();
        String raw = prefs(context).getString(KEY, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Entry e = new Entry();
                e.time = o.optLong("t");
                e.type = o.optString("type");
                e.kind = o.optString("kind");
                e.total = o.optInt("total");
                e.correct = o.optInt("correct");
                e.mistakes = o.optInt("mistakes");
                e.seconds = o.optInt("sec");
                e.failed = o.optBoolean("failed");
                out.add(e);
            }
        } catch (Exception ignored) {
            // corrupt data: start empty
        }
        return out;
    }

    private static void save(Context context, List<Entry> entries) {
        JSONArray arr = new JSONArray();
        for (Entry e : entries) {
            JSONObject o = new JSONObject();
            try {
                o.put("t", e.time);
                o.put("type", e.type);
                o.put("kind", e.kind);
                o.put("total", e.total);
                o.put("correct", e.correct);
                o.put("mistakes", e.mistakes);
                o.put("sec", e.seconds);
                o.put("failed", e.failed);
            } catch (Exception ignored) {
                // skip entry
            }
            arr.put(o);
        }
        prefs(context).edit().putString(KEY, arr.toString()).apply();
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(KEY).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
