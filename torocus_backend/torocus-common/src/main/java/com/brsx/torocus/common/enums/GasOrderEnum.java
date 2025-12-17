package com.brsx.torocus.common.enums;

public enum  GasOrderEnum {


    /**
     *  订单状态:0待支付 1待发货 2已发货3已完成  99取消
     */
    STATUS_UNPAID("0","待支付",1),
    STATUS_UNSEND("1","待发货",1),
    STATUS_BE_SEND("2","已发货",1),
    STATUS_FINISH("3","已完成",1),
    STATUS_CANCEL("99","取消",1),

    ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String desc;


    /**
     * 描述
     **/
    private final int type;

    GasOrderEnum(final String code, final String desc, int type) {
        this.code = code;
        this.desc = desc;
        this.type = type;
    }

    public String code() {
        return this.code;
    }

    public String desc() {
        return this.desc;
    }

    public int type() {
        return this.type;
    }

    public static String getVal(final String code, final int type) {
        GasOrderEnum[] enums = values();
        for (GasOrderEnum gasOrderEnum : enums) {
            if (gasOrderEnum.code().equals(code) && type == gasOrderEnum.type()) {
                return gasOrderEnum.desc();
            }
        }
        return null;
    }

}
