package com.cracker.translation;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.ResourceBundle.Control;

public final class Translations {
	
    private static final String BASE_NAME = "translations.lang";
    
    private static final Control BUNDLE_CONTROL = Control.getNoFallbackControl(Control.FORMAT_DEFAULT);
    
    private ResourceBundle bundle = ResourceBundle.getBundle(BASE_NAME, getInitialLocale(), BUNDLE_CONTROL);
    
	public static final Translations INSTANCE = new Translations();
    
    private Runnable translationListener = () -> {};

    public void setTranslationListener(Runnable listener) {
    	translationListener = listener;
    }
    
    public String get(String key) {
        return bundle.getString(key);
    }
    
    public String get(String key, Object... arguments) {
        return MessageFormat.format(bundle.getString(key), arguments);
    }

    public String get(Enum<?> key) {
        return bundle.getString(key.toString());
    }
    
    public String get(Enum<?> key, Object... arguments) {
        return MessageFormat.format(bundle.getString(key.toString()), arguments);
    }

    public void setLocale(Locale locale) {
        bundle = ResourceBundle.getBundle(BASE_NAME, locale);
        translationListener.run();
    }
    
    public Locale getLocale() {
    	return bundle.getLocale();
    }
    
    private Locale getInitialLocale() {
        Locale systemLocale = Locale.getDefault();

        for (Language language : Language.values()) {
            if (language.locale().getLanguage().equals(systemLocale.getLanguage())) return language.locale();
        }
        return Language.ENGLISH.locale();
    }
}
