package com.brsx.torocus.common.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.*;

/**
 * 중앙화 지갑 Hot Wallet 설정을 관리하는 유틸리티.
 * <p>
 * - 우선순위: 환경 변수 → (추가 구현 시) DB
 * - 환경 변수 키는 {@code HOT_WALLET_{COIN}_ADDRESS} 형태를 사용합니다.
 * - 프라이빗 키는 암호화된 값과 평문 모두 지원합니다. (암호화된 값이 우선)
 */
public final class HotWalletConfig {

    private static final Logger logger = LoggerFactory.getLogger(HotWalletConfig.class);

    private static final Map<String, EnvDefinition> DEFINITIONS = new LinkedHashMap<>();

    static {
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        register("USDT_TRC20");
        register("TRX");
        register("CNM");  // CNM Token (BSC BEP-20)
        register("BNB");
    }

    private HotWalletConfig() {
    }

    private static void register(String coinType) {
        DEFINITIONS.put(
                coinType.toUpperCase(Locale.ROOT),
                new EnvDefinition(
                        coinType.toUpperCase(Locale.ROOT),
                        "HOT_WALLET_" + coinType.toUpperCase(Locale.ROOT) + "_ADDRESS",
                        "HOT_WALLET_" + coinType.toUpperCase(Locale.ROOT) + "_PUBLIC_KEY",
                        "HOT_WALLET_" + coinType.toUpperCase(Locale.ROOT) + "_PRIVATE_KEY",
                        "HOT_WALLET_" + coinType.toUpperCase(Locale.ROOT) + "_PRIVATE_KEY_ENC",
                        "HOT_WALLET_" + coinType.toUpperCase(Locale.ROOT) + "_MIN_BALANCE"
                )
        );
    }
    /**
     * 최소 잔액 임계값
     */
    public static BigDecimal getMinBalance(String coinType) {
        if (coinType == null) {
            return null;
        }
        EnvDefinition definition = DEFINITIONS.get(coinType.toUpperCase(Locale.ROOT));
        if (definition == null || definition.minBalanceKey == null) {
            return null;
        }
        String value = getEnv(definition.minBalanceKey);
        if (value == null) {
            return null;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            logger.warn("잘못된 최소 잔액 값 - key: {}, value: {}", definition.minBalanceKey, value);
            return null;
        }
    }


    /**
     * 지원 중인 코인 리스트
     */
    public static List<String> getSupportedCoins() {
        return new ArrayList<>(DEFINITIONS.keySet());
    }

    /**
     * 환경 변수에서 Hot Wallet 설정을 로드합니다.
     *
     * @param coinType 코인 타입
     * @return HotWalletEnv (환경 정보), 구성되지 않았다면 null
     */
    public static HotWalletEnv loadFromEnv(String coinType) {
        if (coinType == null || coinType.trim().isEmpty()) {
            return null;
        }

        EnvDefinition definition = DEFINITIONS.get(coinType.toUpperCase(Locale.ROOT));
        if (definition == null) {
            logger.warn("지원하지 않는 Hot Wallet 코인 타입 요청: {}", coinType);
            return null;
        }

        String address = getEnv(definition.addressKey);
        String publicKey = getEnv(definition.publicKey);
        String privateKeyPlain = getEnv(definition.privateKeyPlain);
        String privateKeyEncrypted = getEnv(definition.privateKeyEncrypted);

        if ((address == null || address.trim().isEmpty())) {
            return null;
        }

        return new HotWalletEnv(
                definition.coinType,
                address,
                publicKey,
                privateKeyPlain,
                privateKeyEncrypted
        );
    }

    private static String getEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private static class EnvDefinition {
        private final String coinType;
        private final String addressKey;
        private final String publicKey;
        private final String privateKeyPlain;
        private final String privateKeyEncrypted;
        private final String minBalanceKey;

        private EnvDefinition(String coinType, String addressKey, String publicKey,
                              String privateKeyPlain, String privateKeyEncrypted, String minBalanceKey) {
            this.coinType = coinType;
            this.addressKey = addressKey;
            this.publicKey = publicKey;
            this.privateKeyPlain = privateKeyPlain;
            this.privateKeyEncrypted = privateKeyEncrypted;
            this.minBalanceKey = minBalanceKey;
        }
    }

    /**
     * 환경 변수로부터 로드된 Hot Wallet 설정값
     */
    public static class HotWalletEnv {
        private final String coinType;
        private final String address;
        private final String publicKey;
        private final String privateKeyPlain;
        private final String privateKeyEncrypted;

        public HotWalletEnv(String coinType, String address, String publicKey, String privateKeyPlain, String privateKeyEncrypted) {
            this.coinType = coinType;
            this.address = address;
            this.publicKey = publicKey;
            this.privateKeyPlain = privateKeyPlain;
            this.privateKeyEncrypted = privateKeyEncrypted;
        }

        public String getCoinType() {
            return coinType;
        }

        public String getAddress() {
            return address;
        }

        public String getPublicKey() {
            return publicKey;
        }

        /**
            * 평문 프라이빗 키 (환경 변수에 설정된 경우만)
         */
        public String getPrivateKeyPlain() {
            return privateKeyPlain;
        }

        /**
         * 암호화된 프라이빗 키 (환경 변수에 설정된 경우만)
         */
        public String getPrivateKeyEncrypted() {
            return privateKeyEncrypted;
        }

        public boolean hasPrivateKeyInfo() {
            return (privateKeyPlain != null && !privateKeyPlain.isEmpty())
                    || (privateKeyEncrypted != null && !privateKeyEncrypted.isEmpty());
        }
    }
}

