package com.esportify.backend.util;

import java.util.ArrayList;
import java.util.List;

/** Stores a List<String> in one text column (keeps the DB to just two tables). */
public final class ListText {
    private static final String SEP = "||";

    private ListText() {}

    public static String join(List<String> items) {
        if (items == null) return null;
        List<String> clean = new ArrayList<>();
        for (String i : items) if (i != null && !i.isBlank()) clean.add(i.trim());
        return clean.isEmpty() ? null : String.join(SEP, clean);
    }

    public static List<String> split(String text) {
        List<String> out = new ArrayList<>();
        if (text == null || text.isBlank()) return out;
        for (String p : text.split("\\|\\|")) if (!p.isBlank()) out.add(p.trim());
        return out;
    }
}
