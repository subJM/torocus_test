package com.brsx.torocus.common.util;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 订单工具类
 */
public class OrderUtil {

    private OrderUtil() {
    }

    /**
     * 生成订单号
     *
     * @return
     */
    public static String generateOrderSn() {
        StringBuilder sb = new StringBuilder(25);
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }

    /**
     * 生成加油订单编号
     *
     * @return
     */
    public static String createtorocusOrderSn() {
        StringBuilder sb = new StringBuilder(25);
        sb.append("JY");
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }

    /**
     * 生成激活码订单编号
     *
     * @return
     */
    public static String generateActivationCodeOrderSn() {
        StringBuilder sb = new StringBuilder(25);
        sb.append("JH");
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }

    /**
     * 生成提现编号
     *
     * @return
     */
    public static String createWithdrawSn() {
        StringBuilder sb = new StringBuilder(25);
        sb.append("TX");
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }

    /**
     * 生成商品编号
     *
     * @return
     */
    public static String createCommoditySn() {
        StringBuilder sb = new StringBuilder(25);
        sb.append("SP");
        String date = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100000);
        sb.append(draft.toString());
        return sb.toString();
    }

    /**
     * 生成激活码编号
     *
     * @return
     */
    public static String createActiveCodeSn() {
        StringBuilder sb = new StringBuilder(25);
        sb.append("AC");
        String date = String.valueOf(System.currentTimeMillis());
        sb.append(date);
        Integer draft = (int) ((Math.random() * 9 + 1) * 100);
        sb.append(draft.toString());
        return sb.toString();
    }
}
