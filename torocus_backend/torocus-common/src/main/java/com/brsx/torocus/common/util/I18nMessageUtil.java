package com.brsx.torocus.common.util;

import java.util.Locale;

public class I18nMessageUtil {
	
	
	private static final ThreadLocal<Locale> localEvn = new ThreadLocal<Locale>();
	
	
	public static void initCurrentEvn(Locale locale){
		localEvn.set(locale);
	}

	/**
	 * 获取国际化消息
	 * @param key
	 * @return
	 */
	public static String getI18nMsg(String key){
		return AppUtil.getApplicaitonContext().getMessage(key, null, "defualt", localEvn.get());
	}

	public static Locale getLocale(){
		return localEvn.get();
	}
}
