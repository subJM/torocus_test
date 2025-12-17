package com.brsx.torocus.common.config;

import java.util.ArrayList;
import java.util.List;

/**
 * RPC 노드 설정 관리 클래스
 * 환경 변수에서 RPC URL을 읽고, QuickNode/Alchemy 같은 유료 서비스를 우선 사용
 * 공개 RPC를 백업으로 제공
 */
public class RpcConfig {

    // ============================================
    // 환경 변수 키
    // ============================================
    
    // QuickNode/Alchemy 우선 (유료, 안정성 우선)
    public static final String ENV_BTC_RPC_URL = "BTC_RPC_URL";
    public static final String ENV_ETH_RPC_URL = "ETH_RPC_URL";
    public static final String ENV_BNB_RPC_URL = "BNB_RPC_URL";
    public static final String ENV_TRON_RPC_URL = "TRON_RPC_URL";
    public static final String ENV_SOLANA_RPC_URL = "SOLANA_RPC_URL";
    
    // QuickNode/Alchemy API Key (선택사항)
    public static final String ENV_QUICKNODE_API_KEY = "QUICKNODE_API_KEY";
    public static final String ENV_ALCHEMY_API_KEY = "ALCHEMY_API_KEY";
    public static final String ENV_TRON_API_KEY = "TRON_API_KEY";
    
    // ============================================
    // 기본 RPC URL (백업용 공개 RPC)
    // ============================================
    
    // Bitcoin
    public static final String DEFAULT_BTC_RPC_URL = "https://blockstream.info/api/";
    
    // Ethereum (공개 RPC)
    public static final String DEFAULT_ETH_RPC_URL = "https://eth.llamarpc.com";
    
    // BNB Smart Chain (공개 RPC)
    public static final String DEFAULT_BNB_RPC_URL = "https://bsc-dataseed1.binance.org";
    
    // Tron (TronGrid 공개 API)
    public static final String DEFAULT_TRON_RPC_URL = "https://api.trongrid.io";
    
    // Solana (공개 RPC)
    public static final String DEFAULT_SOLANA_RPC_URL = "https://api.mainnet-beta.solana.com";
    
    // ============================================
    // QuickNode RPC URL 템플릿
    // ============================================
    
    public static String getQuickNodeEthUrl(String apiKey) {
        return "https://" + apiKey + ".eth-mainnet.quiknode.pro/";
    }
    
    public static String getQuickNodeBnbUrl(String apiKey) {
        return "https://" + apiKey + ".bsc-mainnet.quiknode.pro/";
    }
    
    public static String getQuickNodeSolanaUrl(String apiKey) {
        return "https://" + apiKey + ".solana-mainnet.quiknode.pro/";
    }
    
    // ============================================
    // Alchemy RPC URL 템플릿
    // ============================================
    
    public static String getAlchemyEthUrl(String apiKey) {
        return "https://eth-mainnet.g.alchemy.com/v2/" + apiKey;
    }
    
    // ============================================
    // TronGrid RPC URL (API Key 사용 시)
    // ============================================
    
    public static String getTronGridUrl(String apiKey) {
        if (apiKey != null && !apiKey.isEmpty()) {
            return "https://api.trongrid.io"; // API Key는 헤더에 추가
        }
        return DEFAULT_TRON_RPC_URL;
    }
    
    // ============================================
    // RPC URL 가져오기 (환경 변수 우선, 백업 RPC 제공)
    // ============================================
    
    /**
     * BTC RPC URL 가져오기
     * @return RPC URL (환경 변수 또는 기본값)
     */
    public static String getBtcRpcUrl() {
        return getEnvOrDefault(ENV_BTC_RPC_URL, DEFAULT_BTC_RPC_URL);
    }
    
    /**
     * ETH RPC URL 가져오기
     * QuickNode/Alchemy 우선, 없으면 공개 RPC
     * @return RPC URL
     */
    public static String getEthRpcUrl() {
        // 1. 환경 변수에서 직접 URL 확인
        String envUrl = System.getenv(ENV_ETH_RPC_URL);
        if (envUrl != null && !envUrl.isEmpty()) {
            return envUrl;
        }
        
        // 2. QuickNode API Key 확인
        String quickNodeKey = System.getenv(ENV_QUICKNODE_API_KEY);
        if (quickNodeKey != null && !quickNodeKey.isEmpty()) {
            return getQuickNodeEthUrl(quickNodeKey);
        }
        
        // 3. Alchemy API Key 확인
        String alchemyKey = System.getenv(ENV_ALCHEMY_API_KEY);
        if (alchemyKey != null && !alchemyKey.isEmpty()) {
            return getAlchemyEthUrl(alchemyKey);
        }
        
        // 4. 기본 공개 RPC
        return DEFAULT_ETH_RPC_URL;
    }
    
    /**
     * BNB RPC URL 가져오기
     * QuickNode 우선, 없으면 공개 RPC
     * @return RPC URL
     */
    public static String getBnbRpcUrl() {
        String envUrl = System.getenv(ENV_BNB_RPC_URL);
        if (envUrl != null && !envUrl.isEmpty()) {
            return envUrl;
        }
        
        String quickNodeKey = System.getenv(ENV_QUICKNODE_API_KEY);
        if (quickNodeKey != null && !quickNodeKey.isEmpty()) {
            return getQuickNodeBnbUrl(quickNodeKey);
        }
        
        return DEFAULT_BNB_RPC_URL;
    }
    
    /**
     * Tron RPC URL 가져오기
     * TronGrid API Key 지원
     * @return RPC URL
     */
    public static String getTronRpcUrl() {
        String envUrl = System.getenv(ENV_TRON_RPC_URL);
        if (envUrl != null && !envUrl.isEmpty()) {
            return envUrl;
        }
        
        return DEFAULT_TRON_RPC_URL;
    }
    
    /**
     * Tron API Key 가져오기 (TronGrid Rate Limit 해제용)
     * @return API Key 또는 null
     */
    public static String getTronApiKey() {
        return System.getenv(ENV_TRON_API_KEY);
    }
    
    /**
     * Solana RPC URL 가져오기
     * QuickNode 우선, 없으면 공개 RPC
     * @return RPC URL
     */
    public static String getSolanaRpcUrl() {
        String envUrl = System.getenv(ENV_SOLANA_RPC_URL);
        if (envUrl != null && !envUrl.isEmpty()) {
            return envUrl;
        }
        
        String quickNodeKey = System.getenv(ENV_QUICKNODE_API_KEY);
        if (quickNodeKey != null && !quickNodeKey.isEmpty()) {
            return getQuickNodeSolanaUrl(quickNodeKey);
        }
        
        return DEFAULT_SOLANA_RPC_URL;
    }
    
    /**
     * 백업 RPC URL 목록 가져오기 (Primary RPC 실패 시 사용)
     * @param coinType 코인 타입 (BTC, ETH, BNB, TRX, SOL)
     * @return 백업 RPC URL 목록
     */
    public static List<String> getBackupRpcUrls(String coinType) {
        List<String> backupUrls = new ArrayList<>();
        
        switch (coinType.toUpperCase()) {
            case "BTC":
                backupUrls.add("https://blockstream.info/api/");
                backupUrls.add("https://mempool.space/api/");
                break;
            case "ETH":
                backupUrls.add("https://eth.llamarpc.com");
                backupUrls.add("https://rpc.ankr.com/eth");
                backupUrls.add("https://ethereum.publicnode.com");
                break;
            case "BNB":
            case "BSC":
                backupUrls.add("https://bsc-dataseed1.binance.org");
                backupUrls.add("https://bsc-dataseed2.binance.org");
                backupUrls.add("https://bsc-dataseed3.binance.org");
                break;
            case "TRX":
            case "TRON":
                backupUrls.add("https://api.trongrid.io");
                backupUrls.add("https://api.tronstack.io");
                break;
            case "SOL":
            case "SOLANA":
                backupUrls.add("https://api.mainnet-beta.solana.com");
                backupUrls.add("https://solana-api.projectserum.com");
                break;
        }
        
        return backupUrls;
    }
    
    // ============================================
    // 유틸리티 메서드
    // ============================================
    
    /**
     * 환경 변수에서 값을 가져오거나 기본값 반환
     * @param envKey 환경 변수 키
     * @param defaultValue 기본값
     * @return 환경 변수 값 또는 기본값
     */
    private static String getEnvOrDefault(String envKey, String defaultValue) {
        String value = System.getenv(envKey);
        return (value != null && !value.isEmpty()) ? value : defaultValue;
    }
}



