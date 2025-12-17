package com.brsx.torocus.common.enums;

public enum RebateLogEnum {

    TYPE_PL("pl","平台"),
    TYPE_D1("d1","一级代理"),
    TYPE_D2("d2","二级代理"),
    TYPE_USER("user","玩家"),

    GAME_FROM_IN("in","内部游戏"),
    GAME_FROM_OUT("out","外部游戏"),
    GAME_FROM_WITHDRAWAL("wd","提现手续费返利"),
    
    
    ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String desc;

    RebateLogEnum(final String code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String code() {
        return this.code;
    }

    public String desc() {
        return this.desc;
    }

    public static String getDesc(String code) {
        for (RebateLogEnum walletLogType : RebateLogEnum.values()) {
            if (code.equals(walletLogType.code())) {
                return walletLogType.desc();
            }
        }
        return null;
    }
}
