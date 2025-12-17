package com.brsx.torocus.common.constant;

import java.math.BigDecimal;

/**
 * 가스비 및 블록체인 설정 상수
 * 환경 변수명 및 기본값 정의
 */
public class GasConfig {

    // ============================================
    // 환경 변수 키 (env.production.template에 정의)
    // ============================================
    
    // RPC URLs
    public static final String ENV_TRON_RPC_URL = "TRON_MAINNET_URL";
    public static final String ENV_ETH_RPC_URL = "ETH_MAINNET_URL";
    public static final String ENV_BNB_RPC_URL = "BNB_MAINNET_URL";
    public static final String ENV_SOLANA_RPC_URL = "SOLANA_MAINNET_URL";
    
    // 마스터 가스 지갑 개인키
    public static final String ENV_TRC20_GAS_MASTER_KEY = "TRC20_GAS_MASTER_PRIVATE_KEY";
    public static final String ENV_ETH_GAS_MASTER_KEY = "ETH_GAS_MASTER_PRIVATE_KEY";
    public static final String ENV_BNB_GAS_MASTER_KEY = "BNB_GAS_MASTER_PRIVATE_KEY";
    public static final String ENV_SOL_GAS_MASTER_KEY = "SOL_GAS_MASTER_PRIVATE_KEY";
    public static final String ENV_BTC_MASTER_KEY = "BTC_MASTER_PRIVATE_KEY";
    
    // 마스터 가스 지갑 주소
    public static final String ENV_TRC20_GAS_MASTER_ADDRESS = "TRC20_GAS_MASTER_ADDRESS";
    public static final String ENV_ETH_GAS_MASTER_ADDRESS = "ETH_GAS_MASTER_ADDRESS";
    public static final String ENV_BNB_GAS_MASTER_ADDRESS = "BNB_GAS_MASTER_ADDRESS";
    public static final String ENV_SOL_GAS_MASTER_ADDRESS = "SOL_GAS_MASTER_ADDRESS";
    public static final String ENV_BTC_MASTER_ADDRESS = "BTC_MASTER_ADDRESS";
    
    // Cold Wallet 주소
    public static final String ENV_COLD_WALLET_TRX = "COLD_WALLET_TRX_ADDRESS";
    public static final String ENV_COLD_WALLET_ETH = "COLD_WALLET_ETH_ADDRESS";
    public static final String ENV_COLD_WALLET_BNB = "COLD_WALLET_BNB_ADDRESS";
    public static final String ENV_COLD_WALLET_SOL = "COLD_WALLET_SOL_ADDRESS";
    public static final String ENV_COLD_WALLET_BTC = "COLD_WALLET_BTC_ADDRESS";
    
    // BEP20/ERC20 컨트랙트 주소
    public static final String ENV_USDT_TRC20_CONTRACT = "USDT_TRC20_CONTRACT_ADDRESS";
    public static final String ENV_USDT_BEP20_CONTRACT = "USDT_BEP20_CONTRACT_ADDRESS";
    
    // ============================================
    // 기본값 (환경 변수 미설정 시 사용)
    // ============================================
    
    // RPC URLs (더미 값 - 실제 배포 시 환경 변수로 교체)
    public static final String DEFAULT_TRON_RPC_URL = "https://api.trongrid.io";
    public static final String DEFAULT_ETH_RPC_URL = "https://mainnet.infura.io/v3/YOUR_INFURA_KEY";
    public static final String DEFAULT_BNB_RPC_URL = "https://bsc-dataseed1.binance.org";
    public static final String DEFAULT_SOLANA_RPC_URL = "https://api.mainnet-beta.solana.com";
    
    // 컨트랙트 주소
    public static final String DEFAULT_USDT_TRC20_CONTRACT = "TR7NHqjeKQxGTCi8q8ZY4pL8otSzgjLj6t";
    public static final String DEFAULT_USDT_BEP20_CONTRACT = "0x55d398326f99059ff77548524606994cd4939a5c";
    
    // ============================================
    // 가스비 충전 설정
    // ============================================
    
    // 가스비 자동 충전 금액 (Native Coin)
    public static final BigDecimal TRC20_GAS_REFILL_AMOUNT = new BigDecimal("15"); // TRX
    public static final BigDecimal ETH_GAS_REFILL_AMOUNT = new BigDecimal("0.01"); // ETH
    public static final BigDecimal BNB_GAS_REFILL_AMOUNT = new BigDecimal("0.005"); // BNB
    public static final BigDecimal SOL_GAS_REFILL_AMOUNT = new BigDecimal("0.01"); // SOL
    public static final BigDecimal BTC_UTXO_REFILL_AMOUNT = new BigDecimal("0.0001"); // BTC (UTXO 수수료용)
    
    // 가스비 최소 임계값 (이하 시 자동 충전)
    public static final BigDecimal TRC20_GAS_MIN_THRESHOLD = new BigDecimal("10"); // TRX
    public static final BigDecimal ETH_GAS_MIN_THRESHOLD = new BigDecimal("0.005"); // ETH
    public static final BigDecimal BNB_GAS_MIN_THRESHOLD = new BigDecimal("0.003"); // BNB
    public static final BigDecimal SOL_GAS_MIN_THRESHOLD = new BigDecimal("0.005"); // SOL
    
    // ============================================
    // 마스터 지갑 최소 잔고 알림 임계값
    // ============================================
    
    public static final BigDecimal TRX_GAS_MASTER_MIN_BALANCE = new BigDecimal("10000"); // TRX
    public static final BigDecimal ETH_GAS_MASTER_MIN_BALANCE = new BigDecimal("1"); // ETH
    public static final BigDecimal BNB_GAS_MASTER_MIN_BALANCE = new BigDecimal("10"); // BNB
    public static final BigDecimal SOL_GAS_MASTER_MIN_BALANCE = new BigDecimal("20"); // SOL
    public static final BigDecimal BTC_MASTER_MIN_BALANCE = new BigDecimal("0.1"); // BTC
    
    // ============================================
    // Hot Wallet 임계값 (초과 시 Cold Wallet 이체)
    // ============================================
    
    public static final BigDecimal HOT_WALLET_THRESHOLD_USDT_TRC20 = new BigDecimal("50000");
    public static final BigDecimal HOT_WALLET_THRESHOLD_TRX = new BigDecimal("100000");
    public static final BigDecimal HOT_WALLET_THRESHOLD_ETH = new BigDecimal("10");
    public static final BigDecimal HOT_WALLET_THRESHOLD_BTC = new BigDecimal("5");
    public static final BigDecimal HOT_WALLET_THRESHOLD_BNB = new BigDecimal("500");
    public static final BigDecimal HOT_WALLET_THRESHOLD_SOL = new BigDecimal("1000");
    
    // ============================================
    // 블록체인별 필요 컨펌 수
    // ============================================
    
    public static final int BTC_REQUIRED_CONFIRMATIONS = 6;
    public static final int ETH_REQUIRED_CONFIRMATIONS = 12;
    public static final int TRX_REQUIRED_CONFIRMATIONS = 19;
    public static final int BNB_REQUIRED_CONFIRMATIONS = 15;
    public static final int SOL_REQUIRED_CONFIRMATIONS = 32;
    
    // ============================================
    // 유틸리티 메서드
    // ============================================
    
    /**
     * 환경 변수에서 값을 가져오거나 기본값 반환
     * @param envKey 환경 변수 키
     * @param defaultValue 기본값
     * @return 환경 변수 값 또는 기본값
     */
    public static String getEnvOrDefault(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }
}

