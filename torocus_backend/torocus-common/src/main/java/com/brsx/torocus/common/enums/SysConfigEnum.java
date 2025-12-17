package com.brsx.torocus.common.enums;

public enum SysConfigEnum {

    NOT_FRIENDS_TIP("not_friends_tip","非好友关系"),
    NOT_EXISTS_GROUPS_TIP("not_exists_groups_tip","当前群已经解散"),
    NOT_EXISTS_GROUPS_MEMBERS_TIP("not_exists_groups_members_tip","你已经不是该群成员"),
    
    
    ////////归集账号配置
    BIT_GUIJI_ADDR_TOROCUS("bit_guiji_addr_torocus","归集地址_torocus"),
    BIT_GUIJI_ADDR_ETH("bit_guiji_addr_eth","归集地址_eth"),
    BIT_GUIJI_ADDR_BTC("bit_guiji_addr_btc","归集地址_btc"),
    BIT_GUIJI_ADDR_USDT("bit_guiji_addr_usdt","归集地址_usdt"),
    BIT_GUIJI_ADDR_XRP("bit_guiji_addr_xrp","归集地址_xrp"),
    
    //归集阈值
    BIT_GUIJI_BEGIN_ERC20("bit_guiji_begin_erc20","bit币种归集阈值ERC20"),
    
    //归集开关
    BIT_GUIJI_SWITCH("bit_guiji_switch","bit币归集开关"),
    
    BIT_LMT_TX_USER_DAY("bit_limt_tx_user_day","限制用户日提现"),
    
    ////////充提限制配置
    BIT_LMT_TX_SERVICE_TOROCUS("bit_limt_tx_service_torocus","torocus手续费"),
    BIT_LMT_TX_SERVICE_MODE_TOROCUS("bit_limt_tx_service_mode_torocus","torocus手续费计算模式"),
    BIT_LMT_LOWEST_CZ_TOROCUS("bit_lmt_lowest_cz_torocus","torocus最低充值数量"),
    BIT_LMT_LOWEST_TX_TOROCUS("bit_lmt_lowest_tx_torocus","torocus最低起提数量"),
    
    BIT_LMT_TX_SERVICE_ETH("bit_limt_tx_service_eth","eth手续费"),
    BIT_LMT_TX_SERVICE_MODE_ETH("bit_limt_tx_service_mode_eth","eth手续费计算模式"),
    BIT_LMT_LOWEST_CZ_ETH("bit_lmt_lowest_cz_eth","eth最低充值数量"),
    BIT_LMT_LOWEST_TX_ETH("bit_lmt_lowest_tx_eth","eth最低起提数量"),
    
    BIT_LMT_TX_SERVICE_USDT("bit_limt_tx_service_usdt","usdt手续费"),
    BIT_LMT_TX_SERVICE_MODE_USDT("bit_limt_tx_service_mode_usdt","usdt手续费计算模式"),
    BIT_LMT_LOWEST_CZ_USDT("bit_lmt_lowest_cz_usdt","usdt最低充值数量"),
    BIT_LMT_LOWEST_TX_USDT("bit_lmt_lowest_tx_usdt","usdt最低起提数量"),
    
    BIT_LMT_TX_SERVICE_BTC("bit_limt_tx_service_btc","btc手续费"),
    BIT_LMT_TX_SERVICE_MODE_BTC("bit_limt_tx_service_mode_btc","btc手续费计算模式"),
    BIT_LMT_LOWEST_CZ_BTC("bit_lmt_lowest_cz_btc","btc最低充值数量"),
    BIT_LMT_LOWEST_TX_BTC("bit_lmt_lowest_tx_btc","btc最低起提数量"),
    
    BIT_LMT_TX_SERVICE_XRP("bit_limt_tx_service_xrp","XRP手续费"),
    BIT_LMT_TX_SERVICE_MODE_XRP("bit_limt_tx_service_mode_xrp","XRP手续费计算模式"),
    BIT_LMT_LOWEST_CZ_XRP("bit_lmt_lowest_cz_xrp","XRP最低充值数量"),
    BIT_LMT_LOWEST_TX_XRP("bit_lmt_lowest_tx_xrp","XRP最低起提数量"),
    
    
    BIT_GAS_ERC20("bit_gas_erc20","gas配置erc20"),  
    BIT_GAS_ETH("bit_gas_eth","gas配置eth"),
    
    
    GAME_SERVICE_RATE("game_service_rate","游戏服务费率"),

    //====APP版本更新
    APPUPDATEDATA("appupdatedata", "app更新数"),
    RUNTIMEENV("runtimeenv", "当前运行环境"),
    SHOW_REDPACKET_PRIVATE("show_redpacket_private", "单人红包展示隐藏"),
    SHOW_REDPACKET_GROUP("show_redpacket_group", "群红包展示隐藏"),
    PRIVATE_REDPACKET_MIN_VALUE("private_redpacket_min_value", "单人红包最小金额"),
    PRIVATE_REDPACKET_MAX_VALUE("private_redpacket_max_value", "单人红包大小金额"),
    GROUP_REDPACKET_MIN_VALUE("group_redpacket_min_value", "群红包最小金额"),
    GROUP_REDPACKET_MAX_VALUE("group_redpacket_max_value", "群红包最大金额"),
    COMMON_USER_INVITE_REWARD_AMOUNT("common_user_invite_reward_amount", "普通用户邀请人奖励金额"),
    COMMON_USER_BE_INVITE_REWARD_AMOUNT("common_user_be_invite_reward_amount", "普通用户被邀请人奖励金额"),

    ;


    /**编码**/
    private final String code;

    /**描述**/
    private final String desc;

    SysConfigEnum(final String code, final String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String code() {
        return this.code;
    }

    public String desc() {
        return this.desc;
    }

}
