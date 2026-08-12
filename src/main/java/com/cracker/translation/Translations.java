package com.cracker.translation;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public final class Translations {

    private static final String BASE_NAME = "translations.gui";
    
    private ResourceBundle bundle = ResourceBundle.getBundle(BASE_NAME, Locale.getDefault());
    
    private TranslationListener listener;
    
    public interface TranslationListener {
        void translationsChanged();
    }

    public void setListener(TranslationListener listener) {
        this.listener = listener;
    }

    private void notifyChange() {
        if (listener != null) listener.translationsChanged();
    }

    public String get(String key) {
        return bundle.getString(key);
    }
    
    public String get(String key, Object... arguments) {
        return MessageFormat.format(bundle.getString(key), arguments);
    }

    public void setLocale(Locale locale) {
        bundle = ResourceBundle.getBundle(BASE_NAME, locale);
        notifyChange();
    }
}
