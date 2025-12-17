package com.brsx.torocus.common.enums;

public enum SysAdvertEnum {

    /**
     * 广告类型
     */
    SYSADVERT_TYPE_CAROUSEL("carousel","轮播广告"),
    SYSADVERT_TYPE_STARTUP("startup","启动广告"),
    SYSADVERT_TYPE_PAY("pay","支付广告"),


    SYSADVERT_IS_DELETE_YES("1","删除"),
    SYSADVERT_IS_DELETE_NO("0","正常"),


    SYSADVERT_STATUS_ENABLE("1","启用"),
    SYSADVERT_STATUS_DISABLE("0","禁用"),

            ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String value;

    SysAdvertEnum(final String code, final String desc) {
        this.code = code;
        this.value = desc;
    }

    public String code() {
        return this.code;
    }

    public String value() {
        return this.value;
    }

    public static String getVal(final String code) {
        SysAdvertEnum[] enums = values();
        for (SysAdvertEnum sysAdvertEnum : enums) {
            if (sysAdvertEnum.code().equals(code)) {
                return sysAdvertEnum.value();
            }
        }
        return null;
    }

}
