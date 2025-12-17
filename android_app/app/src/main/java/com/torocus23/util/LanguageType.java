package com.torocus23.util;

public enum LanguageType {

    CHINESE("zh_CN"),
    ENGLISH("en_US"),
    KOREAN("ko_KR");

    private String language;

    LanguageType(String language) {
        this.language = language;
    }

    public String getLanguage() {
        return language == null ? "" : language;
    }
}
