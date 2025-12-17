package com.brsx.torocus.common.enums;

public enum UserGameLogEnum {

    STATUS_0("0","等待加入"),
    STATUS_1("1","同意"),
    STATUS_2("2","拒绝"),
    STATUS_3("3","结束"),
    STATUS_99("99","过期"),
            ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String desc;


    UserGameLogEnum(final String code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String code() {
        return this.code;
    }

    public String desc() {
        return this.desc;
    }


    public static String getVal(final String code) {
        UserGameLogEnum[] enums = values();
        for (UserGameLogEnum advertEnum : enums) {
            if (advertEnum.code().equals(code)) {
                return advertEnum.desc();
            }
        }
        return null;
    }
}
