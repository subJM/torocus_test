package com.brsx.torocus.common.enums;

public enum AdvertJumpTypeEnum {

    JUMP_EXTERNAL("1","跳转外部链接"),
    NOT_JUMP("2","不进行跳转"),
            ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String desc;


    AdvertJumpTypeEnum(final String code, final String desc) {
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
        AdvertJumpTypeEnum[] enums = values();
        for (AdvertJumpTypeEnum advertEnum : enums) {
            if (advertEnum.code().equals(code)) {
                return advertEnum.desc();
            }
        }
        return null;
    }
}
