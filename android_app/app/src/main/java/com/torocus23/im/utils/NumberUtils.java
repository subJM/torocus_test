package com.torocus23.im.utils;

import java.text.DecimalFormat;

public class NumberUtils {
    /**
     * 将每三个数字加上逗号处理,最后保留两位小数（通常使用金额方面的编辑）示例：9，702.44
     *
     * @param str
     * @return
     */
    public static String addCommaDots(String str) {
        DecimalFormat myformat = new DecimalFormat();
        myformat.applyPattern(",##0.00");
        return myformat.format(Double.parseDouble(str));

    }

    /**
     * 给数字每三位加一个逗号的处理
     *
     * @param str
     * @return
     */
    public static String addComma(String str) {
        DecimalFormat myformat = new DecimalFormat();
        myformat.applyPattern("#,###");
        return myformat.format(Double.parseDouble(str));

    }


    /**
     * 将每三个数字加上逗号处理,最多保留六位小数（通常使用金额方面的编辑）示例：9，702.440000
     *
     * @param text
     * @return
     */
    public static String dataFormat(String text) {
        DecimalFormat df = null;
        if (text.indexOf(".") > 0) {//含有小数
            if (text.length() - text.indexOf(".") - 1 == 0) {
                df = new DecimalFormat("###,##0.");
            } else if (text.length() - text.indexOf(".") - 1 == 1) {//含有一位小数
                df = new DecimalFormat("###,##0.0");
            }else if(text.length() - text.indexOf(".") - 1 == 2){//含有两位小数
                df = new DecimalFormat("###,##0.00");
            }else if(text.length() - text.indexOf(".") - 1 == 3){//含有三位小数
                df = new DecimalFormat("###,##0.000");
            }else if(text.length() - text.indexOf(".") - 1 == 4){//含有四位小数
                df = new DecimalFormat("###,##0.0000");
            }else if(text.length() - text.indexOf(".") - 1 == 5){//含有五位小数
                df = new DecimalFormat("###,##0.00000");
            }else if(text.length() - text.indexOf(".") - 1 == 6){//含有六位小数
                df = new DecimalFormat("###,##0.000000");
            } else {
                df = new DecimalFormat("###,##0.00");//超过保留两位
            }
        } else {//只有整数部分
            df = new DecimalFormat("###,##0");
        }
        double number = 0.0;
        try {
            number = Double.parseDouble(text);
        } catch (Exception e) {
            number = 0.0;
        }
        return df.format(number);

    }
}
