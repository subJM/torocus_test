package com.brsx.torocus.common.enums;

public enum OrderEnum {

    //版本号
    PLATFORM_VERSION(1,"版本号"),

	//支付方式
	PAY_TYPE_WECHAT(1,"微信"),
	PAY_TYPE_ALIPAY(2,"支付宝"),
    PAY_TYPE_WELLAET(3,"余额"),
	
	//订单状态
	STATUS_WAIT(0,"待支付"),
	STATUS_WAIT_DELIVERY(1,"待发货"),
	STATUS_PART_DELIVERY(2,"部分发货"),
	STATUS_DELIVERY(3,"已发货"),
	STATUS_FINISH(88,"已完成"),
	STATUS_CANCEL(99,"取消"),

    //订单类型
    TYPE_SHOP(1,"商城订单"),
    TYPE_RECHARGE(2,"充值订单"),

    //是否结算
    SETTLEMENT_YES(1,"已经结算"),
    SETTLEMENT_NO(0,"未结算"),
            ;

    /**编码**/
    private final Integer code;

    /**描述**/
    private final String desc;

    OrderEnum(final Integer code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer code() {
        return this.code;
    }

    public String desc() {
        return this.desc;
    }
    
    public static Integer convertPayType(String type){
    	if ("WECHAT".equals(type)) {
			return PAY_TYPE_WECHAT.code();
		}
    	if ("ALIPAY".equals(type)) {
			return PAY_TYPE_ALIPAY.code();
		}
    	return null;
    }

    public static String convertStattus(Integer status){
         String desc = "暂无";
         switch (status){
             case 0:
                 desc = OrderEnum.STATUS_WAIT.desc();
                 break;
             case 1:
                 desc = OrderEnum.STATUS_WAIT_DELIVERY.desc();
                 break;
             case 2:
                 desc = OrderEnum.STATUS_PART_DELIVERY.desc();
                 break;
             case 3:
                 desc = OrderEnum.STATUS_DELIVERY.desc();
                 break;
             case 88:
                 desc = OrderEnum.STATUS_FINISH.desc();
                 break;
             case 99:
                 desc = OrderEnum.STATUS_CANCEL.desc();
                 break;
         }
         return desc;
    }

    public static String convertPayType(Integer payType){
        String desc = "暂无";
        switch (payType){
            case 1:
                desc = OrderEnum.PAY_TYPE_WECHAT.desc();
                break;
            case 2:
                desc = OrderEnum.PAY_TYPE_ALIPAY.desc();
                break;
            case 3:
                desc = OrderEnum.PAY_TYPE_WELLAET.desc();
                break;
        }
        return desc;
    }
}
