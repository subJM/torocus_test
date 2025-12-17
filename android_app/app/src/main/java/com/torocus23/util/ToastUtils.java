package com.torocus23.util;

import android.content.Context;
import android.widget.Toast;

/**
 * taost弹框
 */
public class ToastUtils {
    private static Toast toast = null;

    /**
     * toast弹框显示时间短一点
     * @param context
     * @param msg
     */
    public static void showShortToast(Context context, String msg){
        if(context == null){
            return;
        }
        if(toast == null){
            toast = new Toast(context);
            toast = Toast.makeText(context,msg, Toast.LENGTH_SHORT);
        }else{
            toast.setText(msg);
        }
        toast.show();
    }

    /**
     * toast弹框显示时间长一点
     * @param context
     * @param msg
     */
    public static void showLongToast(Context context, String msg){
        if(toast == null){
            toast = new Toast(context);
            toast = Toast.makeText(context,msg, Toast.LENGTH_LONG);
        }else{
            toast.setText(msg);
        }
        toast.show();
    }
}
