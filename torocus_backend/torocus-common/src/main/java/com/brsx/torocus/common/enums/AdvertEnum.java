package com.brsx.torocus.common.enums;

public enum AdvertEnum {

    ADVERT_GAME("1","游戏广告"),
            ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String desc;


    AdvertEnum(final String code, final String desc) {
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
        AdvertEnum[] enums = values();
        for (AdvertEnum advertEnum : enums) {
            if (advertEnum.code().equals(code)) {
                return advertEnum.desc();
            }
        }
        return null;
    }
}
