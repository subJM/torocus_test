package com.brsx.torocus.common.enums;

public enum BitNameType {

    USDT("usdt"),
    TOROCUS("torocus"),
    ETH("eth"),
    BTC("btc"),
    XRP("xrp"),
    REBATE_BALANCE("rebate_balance"),
    GAME_BALANCE("game_balance"),
    ;

    /**
     * 编码
     **/
    private final String code;


    BitNameType(final String code) {
        this.code = code;
    }

    public String code() {
        return this.code;
    }
}
