package com.jordynz.jordyclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class JordyHudText {
    private static final List<String> LINES = new ArrayList<>();

    private JordyHudText() {}

    public static void add(String value) {
        if (value != null && !value.isBlank() && LINES.size() < 8) LINES.add(value.trim());
    }

    public static void clear() { LINES.clear(); }
    public static List<String> lines() { return Collections.unmodifiableList(LINES); }
}
