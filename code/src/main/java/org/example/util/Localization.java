package org.example.util;

import java.util.Locale;
import java.util.ResourceBundle;

public class Localization {
    private static ResourceBundle bundle;

    private Localization() {
        throw new IllegalStateException("Utility class");
    }

    public static void init(Locale locale) {
        bundle = ResourceBundle.getBundle("locales.messages", locale);
    }

    public static String get(String key) {
        return bundle.getString(key);
    }

    public static String get(String key, Object... args) {
        return String.format(get(key), args);
    }
}
