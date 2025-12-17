package com.brsx.torocus.common.enums;

/**
 * 油类型 1 汽油，2 柴油，3 天然气
 */
public enum OliTypeEnum {


    OLI_TYPE_GASOLINE("汽油",1),
    OLI_TYPE_DIESEL("柴油",2),
    OLI_TYPE_TYPE_NATURAL_GAS("天然气",3),

            ;

    /**
     * 中文
     **/
    private final String typeName;

    /**
     *  油类型
     **/
    private final Integer value;

    OliTypeEnum(final String typeName, final Integer value) {
        this.typeName = typeName;
        this.value = value;
    }

    public String typeName() {
        return this.typeName;
    }

    public Integer value() {
        return this.value;
    }

    public static String getTypeName(Integer value) {
        OliTypeEnum[] enums = values();
        for (OliTypeEnum oliTypeEnum : enums) {
            if (oliTypeEnum.value.intValue() == value.intValue()) {
                return oliTypeEnum.typeName();
            }
        }
        return null;
    }

}
