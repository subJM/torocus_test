package com.brsx.torocus.common.constant;

import com.brsx.torocus.common.config.RpcConfig;

/**
 * 比特币常量
 * @author Administrator
 *
 */
public class BitCoinConstant {
	public static final String walletFilePath = "/www/torocus/wallet";
//	public static final String walletFilePath = "C:\\work\\feiyu\\wlt";
	// RPC URL은 환경 변수에서 읽도록 변경 (RpcConfig 사용)
	public static String BSC_20_RPC = RpcConfig.getBnbRpcUrl();
	public static final String USDT_TRX_TRON = "USDT_TRX";
	public static final String BIT_TOROCUS_ERC20 = "TOROCUS_ERC20";//
	
	public static final String BIT_TOROCUS_TRC20 = "TOROCUS_TRC20";

	public static final String BIT_TOROCUS_BSC20 = "TOROCUS_BSC";
	
	// 지원하지 않는 코인 (4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB)
	// public static final String BIT_ETH = "ETH";
	// public static final String BIT_BTC = "BTC";
	// public static final String BIT_USDT = "USDT_ERC20";
	// public static final String BIT_XRP = "XRP";
	
	public static final String BIT_TRX = "TRX";

	public static final String BIT_BSC = "BSC";
	public static final String EVC_TRC20 = "EVC_TRC20";
	
	// CNM Token (BSC BEP-20)
	public static final String BIT_CNM = "CNM";
	public static final String BIT_CNM_BSC20 = "CNM_BSC";
	public static String CNM_CONTRACT_ADDRESS = "0xD350Ad851fEfAd9c4Ef0c3697a594507cEf32252";

	/**
	 * U盾币种代码
	 */
	public static final Integer UDUN_TRCUSDT = 195; //TRX代币-TRC20
	public static final Integer UDUN_FIL = 2307; //FIL
	public static final Integer UDUN_ETH = 60; //ETH
	public static final Integer UDUN_TOROCUS_TRC20 = 195;
	public static final String UDUN_TOROCUS_TRC20_SUBCODE = "TVEp9RBLCHxM35nWkaGKFDgv1MT5E2o8qJ";

	public static final Integer BSC = 56; //BSC
	public static final String BSC_TOROCUS_SUBCODE = "0xd5ef27E90e0Bc02255AF37F868000C4f5B0Be4C2";


	/**待处理**/
	public static final String STATUS_WAIT = "wait";
	/**待审核**/
	public static final String STATUS_WAITSH = "waitsh";
	/**驳回**/
	public static final String STATUS_REJECT = "reject";
	/**处理中**/
	public static final String STATUS_PROCESS = "process";
	/**失败**/
	public static final String STATUS_FAIL = "fail";
	/**完成**/
	public static final String STATUS_SUCCESS = "success";
	
	
	/**转入通知**/
	public static final String OP_IN = "1";
	/**转出通知**/
	public static final String OP_OUT = "2";
	/**转出到游戏通知**/
	public static final String OUT_TO_GAME = "3";
	/** 游戏金币转出 **/
	public static final String OUT_TO_GAME_SGUO = "33";
	/**来源游戏金通知**/
	public static final String IN_FROM_GAME = "4";
	/**来源返利金通知**/
	public static final String IN_FROM_REBATE = "5";

	/**通知里面交易成功**/
	public static final String notice_trade_state1 = "1";
	/**通知里面交易失败**/
	public static final String notice_trade_state2 = "2";

	/*** TOROCUS_BSC****/
	// RPC URL은 환경 변수에서 읽도록 변경 (RpcConfig 사용)
	public static String RPC = RpcConfig.getBnbRpcUrl();
	public static String contractAddress = "0xd5ef27e90e0bc02255af37f868000c4f5b0be4c2"; // 代币合约地址

//    private final static String corePrivateKey = "bdfed496a133bded7af9da1d14a0b2c1f4863581a8fec0cee4d03a9cb644b400"; // 私钥
//    private final static String coreAddress = "0x454D4EdCA90f713F04f0CC204035be9a9dD22EE4"; // 中心账户地址

	public static String corePrivateKey = "0x44241d26e4184d396e80bd4e9dcdf1632f456319e87e87e8495b45de4b27ab92"; // 私钥
	public static String coreAddress = "0x8D055f42765569623f5a272846adc96292d25c03"; // 中心账户地址
}
