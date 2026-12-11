package me.rexsystems.rexGlows.config;

import java.util.Locale;

public enum TabMode {
    AUTO,
    API,
    PLACEHOLDER,
    OFF;

    public static TabMode parse(String value) {
        if (value == null) {
            return AUTO;
        }
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return AUTO;
        }
    }
}
