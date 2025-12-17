package com.brsx.torocus.common.constant;

public class OrderConstant {


    /**状态:待支付**/
    public static final Integer STATUS_WAIT = 0;
    /**状态:支付成功**/
    public static final Integer STATUS_SUCCESS = 1;
    /**状态:支付失败**/
    public static final Integer STATUS_FAIL = 2;
    /**状态:取消**/
    public static final Integer STATUS_CANCEL = 3;
    /**状态:超时**/
    public static final Integer STATUS_TIMEOUT = 99;

    /**支付方式:微信**/
    public static final String PAY_TYPE_WECHAT = "wechat";

    /**支付方式:支付宝**/
    public static final String PAY_TYPE_ALIPAY = "alipay";


    /**结算状态:待结算**/
    public static final Integer SETTLEMENT_STATUS_WAIT = 0;
    /**结算状态:已结算**/
    public static final Integer SETTLEMENT_STATUS_DONE = 1;


    /**订单商品类型 主商品**/
    public static final String ITEM_TYPE_MAIN = "MAIN";
    /**订单商品类型 赠送商品**/
    public static final String ITEM_TYPE_GIVING = "GIVING";

    /**赠送商品类型 主商品**/
    public static final Integer GIVE_TYPE_torocus = 1;
    /**赠送商品类型 赠送商品**/
    public static final Integer GIVE_TYPE_AI = 2;





}
