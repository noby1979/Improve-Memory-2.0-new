package com.sopm.improvememory;

import android.content.Context;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Reads the word modules shipped in the assets folder. */
public class Modules {

    private static final Map<String, List<String>> cache = new HashMap<>();

    public static String[] list(Context context) {
        try {
            String[] files = context.getAssets().list("Modules");
            if (files == null) {
                return new String[0];
            }
            List<String> names = new ArrayList<>();
            for (String f : files) {
                if (f.toLowerCase().endsWith(".txt")) {
                    names.add(f.substring(0, f.length() - 4));
                }
            }
            names.sort(String.CASE_INSENSITIVE_ORDER);
            return names.toArray(new String[0]);
        } catch (IOException e) {
            return new String[0];
        }
    }

    public static List<String> lines(Context context, String name) {
        List<String> cached = cache.get(name);
        if (cached != null) {
            return cached;
        }
        List<String> lines = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(
                new InputStreamReader(context.getAssets().open("Modules/" + name + ".txt"), "UTF-8"))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    lines.add(line);
                }
            }
        } catch (IOException ignored) {
            // empty module
        }
        cache.put(name, lines);
        return lines;
    }

    /** All picture file names found in the Pictures asset folder. */
    public static String[] pictures(Context context) {
        try {
            String[] files = context.getAssets().list("Pictures");
            if (files == null) {
                return new String[0];
            }
            List<String> pics = new ArrayList<>();
            for (String f : files) {
                String lower = f.toLowerCase();
                if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")) {
                    pics.add("Pictures/" + f);
                }
            }
            pics.sort(String.CASE_INSENSITIVE_ORDER);
            return pics.toArray(new String[0]);
        } catch (IOException e) {
            return new String[0];
        }
    }

    public static String[] sorted(String[] values) {
        String[] copy = Arrays.copyOf(values, values.length);
        Arrays.sort(copy);
        return copy;
    }
}
