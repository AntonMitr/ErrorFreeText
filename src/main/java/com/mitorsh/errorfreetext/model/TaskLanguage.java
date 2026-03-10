package com.mitorsh.errorfreetext.model;

import java.util.Locale;

public enum TaskLanguage {
    RU("ru"),
    EN("en");

    private final String yandexLang;

    TaskLanguage(String yandexLang) {
        this.yandexLang = yandexLang;
    }

    public String toYandexLang() {
        return yandexLang;
    }

    public static TaskLanguage fromString(String value) {
        if (value == null) {
            throw new IllegalArgumentException("language is null");
        }
        return TaskLanguage.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }
}

