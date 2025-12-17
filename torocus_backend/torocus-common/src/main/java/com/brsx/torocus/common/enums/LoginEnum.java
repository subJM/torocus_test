package com.brsx.torocus.common.enums;

public enum LoginEnum {

    /**
     * 登录方式
     */
    LOGIN_BY_PASSWORD("1","密码登录"),
    LOGIN_BY_SMSCODE("2","验证码登录"),
    LOGIN_BY_WECHAT("3","微信登录"),
    LOGIN_BY_QQ("4","QQ登录"),
    LOGIN_BY_ONE_CLICK("5","一键登录"),
    LOGIN_BY_APPLE("6","苹果登录"),

    ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String value;

    LoginEnum(final String code, final String desc) {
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
        LoginEnum[] enums = values();
        for (LoginEnum sysAdvertEnum : enums) {
            if (sysAdvertEnum.code().equals(code)) {
                return sysAdvertEnum.value();
            }
        }
        return null;
    }

}
