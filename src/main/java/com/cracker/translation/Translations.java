package com.cracker.translation;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public final class Translations {

    private static final String BASE_NAME = "translations.gui";
    
    private ResourceBundle bundle = ResourceBundle.getBundle(BASE_NAME, Locale.getDefault());
    
    private Runnable translationListener;

    public void setTranslationListener(Runnable listener) {
    	translationListener = listener;
    }

    public String get(String key) {
        return bundle.getString(key);
    }
    
    public String get(String key, Object... arguments) {
        return MessageFormat.format(bundle.getString(key), arguments);
    }

    public void setLocale(Locale locale) {
        bundle = ResourceBundle.getBundle(BASE_NAME, locale);
        translationListener.run();
    }
}
