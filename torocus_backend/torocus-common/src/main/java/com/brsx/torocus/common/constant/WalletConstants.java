package com.brsx.torocus.common.constant;

/**
 * wallet相关
 * @author Administrator
 *
 */
public class WalletConstants {

	/**钱包流水类型--发红包**/
	public static final String LOG_TYPE_SDPKS = "sendredpackets";
	/**钱包流水类型--领红包**/
	public static final String LOG_TYPE_RCPKS = "rcredpackets";
	/**钱包流水类型--退回红包**/
	public static final String LOG_TYPE_RETURNPKS = "redpacket_return";
	/**钱包流水类型--赔付**/
	public static final String LOG_TYPE_CLAIMOUT = "claimout";
	/**钱包流水类型--赔付受益**/
	public static final String LOG_TYPE_CLAIMOIN = "claimin";
	/**钱包流水类型--游戏押金**/
	public static final String GAME_CASH_PLEDGE = "game_cash_pledge";
	/**钱包流水类型--退回游戏押金**/
	public static final String RETURN_GAME_CASH_PLEDGE = "return_game_cash_pledge";
	/**钱包流水类型--游戏奖金**/
	public static final String GAME_BONUS = "game_bonus";
	/**钱包流水类型--代理分红**/
	public static final String REBATE = "rebate";
	/**钱包流水类型--上级邀请奖励**/
	public static final String BE_INVITE_REWARD = "be_invite_reward";
	/**钱包流水类型--邀请奖励**/
	public static final String INVITE_REWARD = "invite_reward";

	/**钱包流水类型--TOROCUS转游戏金**/
	public static final String TOROCUS_TO_GAME = "torocus_to_game";
	/**钱包流水类型--游戏金来源于TOROCUS**/
	public static final String GAME_FROM_TOROCUS = "game_from_torocus";
	/**钱包流水类型--游戏金转TOROCUS**/
	public static final String GAME_TO_TOROCUS = "game_to_torocus";
	/**钱包流水类型--TOROCUS来源于游戏金**/
	public static final String TOROCUS_FROM_GAME = "torocus_from_game";
	/**钱包流水类型--TOROCUS转返利金**/
	public static final String TOROCUS_TO_REBATE = "torocus_to_rebate";
	/**钱包流水类型--返利金来源于TOROCUS**/
	public static final String REBATE_FROM_TOROCUS = "rebate_from_torocus";
	/**钱包流水类型--游戏金转返利金**/
	public static final String GAME_TO_REBATE = "game_to_rebate";
	/**钱包流水类型--返利金来源于游戏金**/
	public static final String REBATE_FROM_GAME = "rebate_from_game";
	/**钱包流水类型--返利金转TOROCUS**/
	public static final String REBATE_TO_TOROCUS = "rebate_to_torocus";
	/**钱包流水类型--TOROCUS来源于返利金**/
	public static final String TOROCUS_FROM_REBATE = "torocus_from_rebate";
	/**钱包流水类型--返利金转游戏金**/
	public static final String REBATE_TO_GAME = "rebate_to_game";
	/**钱包流水类型--游戏金来源于返利金**/
	public static final String GAME_FROM_REBATE = "game_from_rebate";

	/**钱包流水类型--游戏金转出到外部游戏消费**/
	public static final String GAME_BALANCE_TO_OUT_GAME = "game_balance_to_out_game";
	/**钱包流水类型--TRX 划转到 BSC TOROCUS* */
	public static final String TOROCUS_TRX_TO_BSC = "trx_to_bsc";

	/**钱包流水类型--后台用户提现到返利钱包**/
	public static final String SYS_CASH_TO_APP_REBATE = "sys_cash_to_app_rebate";

	
	public static final String BIT_TOROCUSERC20_ADD = "bit_torocus_add";
	
	public static final String BIT_TOROCUSERC20_DEC = "bit_torocus_dec";
	
    public static final String BIT_ETH_ADD = "bit_eth_add";
	
	public static final String BIT_ETH_DEC = "bit_eth_dec";
	
    public static final String BIT_BTC_ADD = "bit_btc_add";
	
	public static final String BIT_BTC_DEC = "bit_btc_dec";
	
    public static final String BIT_USDT_ADD = "bit_ustd_add";
	
	public static final String BIT_USDT_DEC = "bit_ustd_dec";

	
}
