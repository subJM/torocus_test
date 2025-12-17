package com.brsx.torocus.common.enums;

public enum SysUserEnum {

    //待审核
    STATUS_WAIT(2, "待审核"),
    //通过
    STATUS_PASS(1, "启用"),
    //禁用
    STATUS_BAN(0, "禁用"),
    //不通过
    STATUS_NO_PASS(3, "驳回"),


    //管理员
    TYPE_ADMIN(1, "管理员"),
    //县级代理
    TYPE_COUNTY(2, "县级代理"),
    //市级代理
    TYPE_CITY(3, "市级代理"),
    //省级代理
    TYPE_PROVINCE(4, "省级代理"),
    //合伙人
    TYPE_PARTNER(5, "合伙人"),


    //已删除
    DELETE_NO(0, "未删除"),
    //未删除
    DELETE_YES(1, "删除"),

    ;

    /**
     * 编码
     **/
    private final Integer code;

    /**
     * 描述
     **/
    private final String desc;

    SysUserEnum(final Integer code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    public Integer code() {
        return this.code;
    }

    public String desc() {
        return this.desc;
    }

    public static String convertType(Integer type) {
        String desc = "暂无";
        switch (type) {
            case 1:
                desc = SysUserEnum.TYPE_ADMIN.desc();
                break;
            case 2:
                desc = SysUserEnum.TYPE_COUNTY.desc();
                break;
            case 3:
                desc = SysUserEnum.TYPE_CITY.desc();
                break;
            case 4:
                desc = SysUserEnum.TYPE_PROVINCE.desc();
                break;
            case 5:
                desc = SysUserEnum.TYPE_PARTNER.desc();
                break;
        }
        return desc;
    }
}
