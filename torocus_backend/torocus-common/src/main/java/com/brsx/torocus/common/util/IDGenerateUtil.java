package com.brsx.torocus.common.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * ID工具类
 */
public class IDGenerateUtil {

    private IDGenerateUtil() {
        throw new RuntimeException("禁止实例化");
    }

    /**
     * 生成用户ID
     *
     * @return
     */
    public static String UID() {
        StringBuilder sb = new StringBuilder(23);
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }

    /**
     * 生成登录日志ID
     *
     * @return
     */
    public static String userLoginLogId() {
        StringBuilder sb = new StringBuilder(25);
        sb.append("UL");
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }



}
