package com.torocus23.util;

import android.content.Context;
import android.graphics.Point;
import android.os.Build;
import android.view.Display;
import android.view.WindowManager;

public class ScreenUtil {
    /**
     * 获取屏幕宽度
     * @param mContext
     * @return
     */
    public static int getWidth(Context mContext){
        WindowManager manager = (WindowManager) mContext
                .getSystemService(mContext.WINDOW_SERVICE);
        Display display = manager.getDefaultDisplay();
        Point point = new Point();
        if(Build.VERSION.SDK_INT < 17) {
            display.getSize(point);
        } else {
            display.getRealSize(point);
        }
        return point.x;
    }

    /**
     * 获取屏幕高度
     * @param mContext
     * @return
     */
    public static int getHeight(Context mContext){
        WindowManager manager = (WindowManager) mContext
                .getSystemService(mContext.WINDOW_SERVICE);
        Display display = manager.getDefaultDisplay();
        Point point = new Point();
        if(Build.VERSION.SDK_INT < 17) {
            display.getSize(point);
        } else {
            display.getRealSize(point);
        }
        return point.y;
    }
}
