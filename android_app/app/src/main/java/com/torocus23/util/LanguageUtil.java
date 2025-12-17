package com.torocus23.util;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.util.Locale;

public class LanguageUtil {
    private static final String TAG = "LanguageUtil";

    /**
     * @param context
     * @param //newLanguage 想要切换的语言类型 比如 "en" ,"zh","ko"
     */
    @SuppressWarnings("deprecation")
    public static void changeAppLanguage(Context context, String newLanguage) {
        if (TextUtils.isEmpty(newLanguage)) {
            return;
        }
        if("zh_CN".equals(newLanguage)){
            newLanguage = "ch";
        }
        Resources resources = context.getResources();
        Configuration configuration = resources.getConfiguration();
        //获取想要切换的语言类型
        Locale locale = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            locale = getLocaleByLanguage(newLanguage);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLocale(locale);
        }
        // updateConfiguration
        DisplayMetrics dm = resources.getDisplayMetrics();
        resources.updateConfiguration(configuration, dm);
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public static Locale getLocaleByLanguage(String language) {
        Locale locale = Locale.ENGLISH; // Default to English
        if (language == null || language.isEmpty()) {
            return locale;
        }
        
        // Normalize language string
        String normalizedLanguage = language.toLowerCase();
        if (normalizedLanguage.equals("chinese") || normalizedLanguage.equals("zh_cn") || normalizedLanguage.equals("ch")) {
            locale = Locale.SIMPLIFIED_CHINESE;
        } else if (normalizedLanguage.equals("english") || normalizedLanguage.equals("en_us") || normalizedLanguage.equals("en")) {
            locale = Locale.ENGLISH;
        } else if (normalizedLanguage.equals("korean") || normalizedLanguage.equals("ko_kr") || normalizedLanguage.equals("ko")) {
            locale = Locale.forLanguageTag("ko-KR");
        } else if (language.equals(LanguageType.CHINESE.getLanguage())) {
            locale = Locale.SIMPLIFIED_CHINESE;
        } else if (language.equals(LanguageType.ENGLISH.getLanguage())) {
            locale = Locale.ENGLISH;
        } else if (language.equals(LanguageType.KOREAN.getLanguage())) {
            locale = Locale.forLanguageTag(language);
        } else {
            locale = Locale.forLanguageTag(language);
        }
        Log.d(TAG, "getLocaleByLanguage: " + language + " -> " + locale.getDisplayName());

        return locale;
    }

    public static Context attachBaseContext(Context context, String language) {
        Log.d(TAG, "attachBaseContext: " + Build.VERSION.SDK_INT);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            return updateResources(context, language);
        } else {
            return context;
        }
    }

    @TargetApi(Build.VERSION_CODES.N)
    private static Context updateResources(Context context, String language) {
        Resources resources = context.getResources();
        if("zh_CN".equals(language)){
            language = "ch";
        }
        Locale locale = LanguageUtil.getLocaleByLanguage(language);

        Configuration configuration = resources.getConfiguration();
        configuration.setLocale(locale);
        configuration.setLocales(new LocaleList(locale));
        return context.createConfigurationContext(configuration);
    }
}
