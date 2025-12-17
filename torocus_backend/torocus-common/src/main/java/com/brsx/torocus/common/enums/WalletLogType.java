package com.brsx.torocus.common.enums;

public enum WalletLogType {

    //WITHDRAW("withdraw", "提现"),
    //SDREDPK("sdredpk", "发红包"),
    //RCREDPK("rcredpk", "领红包"),
    //RTREDPK("rtredpk", "退回红包"),
    //THREEDIST("threedist", "三级分销"),
    //PLATFORM("platform", "平台费用"),
    //PLATFORM_THREEDIST_LEAK("platform_threedist_leak", "分销平台捡漏"),
    //AGENT("agent", "代理分利"),
    //USERSHARE("usershare", "用户分红"),
    //PLATFORM_USERSHARE_LEAK("platform_usershare_leak", "用户分红捡漏"),
    //PURCHASE("purchase", "购买商品"),
    //CASHOUT("cashout", "用户提现"),
    //CASHRETURN("cashreturn", "提现驳回退款"),
    //UNSHARE("unshare", "待分红资金进池"),
    //HADSHARED("hadshared", "用户分红出池"),

    //========================================================以下为新增
    //TEAM_AGENT("TEAM_AGENT", "团队业绩分利"),
    //TRANSFERADD("transferadd", "转账收款"),
    //TRANSFERSUB("transfersub", "转账付款"),
    //ALLOWANCE("allowance", "津贴"),
    //READYALLOWANCEINTO("readyAllowanceInto", "预备津贴进池"),
    //ALLOWANCEINTO("allowanceInto", "津贴进池"),
    REDPACKET_RETURN("rtredpackets", "退回红包"),
    BIT_BACK("bit_back", "提币退回"),
    BIT_OUT("bit_out", "提币"),
    ;

    /**
     * 编码
     **/
    private final String code;

    /**
     * 描述
     **/
    private final String desc;

    WalletLogType(final String code, final String desc) {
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
        for (WalletLogType walletLogType : WalletLogType.values()) {
            if (code.equals(walletLogType.code())) {
                return walletLogType.desc();
            }
        }
        return null;
    }
}
