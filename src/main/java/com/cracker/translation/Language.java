package com.cracker.translation;

import java.util.Locale;

public enum Language {

    ENGLISH("English", Locale.of("en")),
    GERMAN("Deutsch", Locale.of("de")),
	ROMANI("Română", Locale.of("ro")),
    SPANISH("Español", Locale.of("es"));

    private final String displayName;
    private final Locale locale;

    Language(String displayName, Locale locale) {
        this.displayName = displayName;
        this.locale = locale;
    }

    public Locale locale() {
        return locale;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
