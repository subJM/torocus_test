package com.torocus23.util;

/**
 * Describe:防止用户快速点击
 **/
public class FastClickUtils {
    private static final int MIN_DELAY_TIME = 300;  // 两次点击间隔不能少于200ms
    private static long lastClickTime;

    public static boolean isFastClick() {
        boolean flag = true;
        long currentClickTime = System.currentTimeMillis();
        if ((currentClickTime - lastClickTime) >= MIN_DELAY_TIME) {
            flag = false;
        }
        lastClickTime = currentClickTime;
        return flag;
    }

}
