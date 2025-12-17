package com.brsx.torocus.common.util.wallet;

import com.brsx.torocus.common.util.Credential;
import org.bitcoinj.core.Address;
import org.bitcoinj.core.ECKey;
import org.bitcoinj.core.NetworkParameters;
import org.bitcoinj.params.MainNetParams;
import org.bitcoinj.params.TestNet3Params;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.web3j.crypto.Keys;

import java.math.BigInteger;
import java.security.SecureRandom;

/**
 * 모든 코인 주소 생성 유틸리티 클래스
 * BTC, ETH, TRX, BNB, SOL, USDT ERC20, USDT TRC20, CNM 지원
 */
public class AddressGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(AddressGenerator.class);
    private static final SecureRandom secureRandom = new SecureRandom();
    
    /**
     * 주소 생성 결과 클래스
     */
    public static class AddressResult {
        private String address;
        private String privateKey;
        private String publicKey;
        
        public AddressResult(String address, String privateKey, String publicKey) {
            this.address = address;
            this.privateKey = privateKey;
            this.publicKey = publicKey;
        }
        
        public String getAddress() {
            return address;
        }
        
        public String getPrivateKey() {
            return privateKey;
        }
        
        public String getPublicKey() {
            return publicKey;
        }
    }
    
    /**
     * BTC 주소 생성 (SegWit Native - bc1...)
     * @param network "mainnet" 또는 "testnet"
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateBtcAddress(String network) {
        try {
            NetworkParameters params = "mainnet".equalsIgnoreCase(network) 
                ? MainNetParams.get() 
                : TestNet3Params.get();
            
            // 새로운 프라이빗 키 생성
            ECKey ecKey = new ECKey(secureRandom);
            BigInteger privateKey = ecKey.getPrivKey();
            
            // SegWit 주소 생성 (bc1...)
            Address segWitAddress = org.bitcoinj.core.Address.fromKey(params, ecKey, 
                org.bitcoinj.script.Script.ScriptType.P2WPKH);
            
            String address = segWitAddress.toString();
            String privateKeyHex = privateKey.toString(16);
            String publicKeyHex = ecKey.getPublicKeyAsHex();
            
            logger.info("BTC 주소 생성 완료: {}", address);
            return new AddressResult(address, privateKeyHex, publicKeyHex);
            
        } catch (Exception e) {
            logger.error("BTC 주소 생성 실패", e);
            throw new RuntimeException("BTC 주소 생성 실패: " + e.getMessage(), e);
        }
    }
    
    /**
     * ETH 주소 생성
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateEthAddress() {
        try {
            org.web3j.crypto.ECKeyPair keyPair = Keys.createEcKeyPair();
            if (keyPair == null) {
                logger.error("Keys.createEcKeyPair()가 null을 반환했습니다");
                throw new RuntimeException("키 페어 생성 실패: Keys.createEcKeyPair()가 null을 반환했습니다");
            }
            
            String addressHex = Keys.getAddress(keyPair);
            if (addressHex == null || addressHex.trim().isEmpty()) {
                logger.error("Keys.getAddress()가 null 또는 빈 문자열을 반환했습니다");
                throw new RuntimeException("주소 생성 실패: Keys.getAddress()가 null 또는 빈 문자열을 반환했습니다");
            }
            
            String address = "0x" + addressHex;
            
            // Ethereum/BSC 주소 형식 검증: 0x로 시작, 42자
            if (!address.startsWith("0x") || address.length() != 42) {
                logger.error("생성된 주소가 올바른 Ethereum 형식이 아닙니다 - address: {}, length: {}", address, address.length());
                throw new RuntimeException("주소 생성 실패: 생성된 주소가 올바른 Ethereum 형식이 아닙니다: " + address);
            }
            
            String privateKey = keyPair.getPrivateKey().toString(16);
            String publicKey = keyPair.getPublicKey().toString(16);
            
            if (privateKey == null || privateKey.trim().isEmpty() || 
                publicKey == null || publicKey.trim().isEmpty()) {
                logger.error("생성된 키가 비어있습니다 - privateKey: {}, publicKey: {}", 
                    privateKey != null ? "exists" : "null", publicKey != null ? "exists" : "null");
                throw new RuntimeException("주소 생성 실패: 생성된 키가 비어있습니다");
            }
            
            logger.info("ETH 주소 생성 완료: {}", address);
            return new AddressResult(address, privateKey, publicKey);
            
        } catch (RuntimeException e) {
            // 이미 로깅된 RuntimeException은 재던지기
            throw e;
        } catch (Exception e) {
            logger.error("ETH 주소 생성 실패", e);
            throw new RuntimeException("ETH 주소 생성 실패: " + e.getMessage(), e);
        }
    }
    
    /**
     * BNB (BSC) 주소 생성 (ETH와 동일한 형식)
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateBnbAddress() {
        // BNB는 ETH와 동일한 주소 형식 사용
        return generateEthAddress();
    }
    
    /**
     * CNM (BSC BEP-20) 주소 생성 (BNB와 동일한 형식)
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateCnmAddress() {
        // CNM은 BSC 토큰이므로 BNB와 동일한 주소 형식 사용
        return generateBnbAddress();
    }
    
    /**
     * USDT ERC20 주소 생성 (ETH와 동일한 형식)
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateUsdtErc20Address() {
        // USDT ERC20는 ETH와 동일한 주소 형식 사용
        return generateEthAddress();
    }
    
    /**
     * TRX 주소 생성
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateTrxAddress() {
        try {
            Credential credential = Credential.create();
            if (credential == null) {
                logger.error("Credential.create()가 null을 반환했습니다");
                throw new RuntimeException("Credential 생성 실패: Credential.create()가 null을 반환했습니다");
            }
            
            com.brsx.torocus.common.util.usdt.Address addressObj = credential.getAddress();
            if (addressObj == null) {
                logger.error("credential.getAddress()가 null을 반환했습니다");
                throw new RuntimeException("주소 생성 실패: credential.getAddress()가 null을 반환했습니다");
            }
            
            String address = addressObj.toString(); // Base58 형식
            if (address == null || address.trim().isEmpty()) {
                logger.error("생성된 주소가 비어있습니다");
                throw new RuntimeException("주소 생성 실패: 생성된 주소가 비어있습니다");
            }
            
            // TRON 주소 형식 검증: T로 시작, 34자
            if (!address.startsWith("T") || address.length() != 34) {
                logger.error("생성된 주소가 올바른 TRON 형식이 아닙니다 - address: {}, length: {}", address, address.length());
                throw new RuntimeException("주소 생성 실패: 생성된 주소가 올바른 TRON 형식이 아닙니다: " + address);
            }
            
            String privateKey = credential.getPrivateKey();
            String publicKey = credential.getPublicKey();
            
            if (privateKey == null || privateKey.trim().isEmpty() || 
                publicKey == null || publicKey.trim().isEmpty()) {
                logger.error("생성된 키가 비어있습니다 - privateKey: {}, publicKey: {}", 
                    privateKey != null ? "exists" : "null", publicKey != null ? "exists" : "null");
                throw new RuntimeException("주소 생성 실패: 생성된 키가 비어있습니다");
            }
            
            logger.info("TRX 주소 생성 완료: {}", address);
            return new AddressResult(address, privateKey, publicKey);
            
        } catch (RuntimeException e) {
            // 이미 로깅된 RuntimeException은 재던지기
            throw e;
        } catch (Exception e) {
            logger.error("TRX 주소 생성 실패", e);
            throw new RuntimeException("TRX 주소 생성 실패: " + e.getMessage(), e);
        }
    }
    
    /**
     * USDT TRC20 주소 생성 (TRX와 동일한 주소 형식)
     * Tron 네트워크에서는 TRX와 USDT TRC20가 동일한 주소를 사용
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateUsdtTrc20Address() {
        // USDT TRC20는 TRX와 동일한 Tron 주소 사용
        return generateTrxAddress();
    }
    
    /**
     * SOL 주소 생성
     * 주의: 실제 Solana 주소 생성은 네이티브 라이브러리나 Web3.js 브리지가 필요할 수 있음
     * 현재는 기본 구현 제공
     * @return AddressResult (주소, 프라이빗 키, 퍼블릭 키)
     */
    public static AddressResult generateSolAddress() {
        try {
            // Solana 주소 생성은 Ed25519 키 페어 기반
            // 실제 구현을 위해서는 Solana Web3.js Java 라이브러리 또는 JNI 필요
            // 현재는 더미 구현 (실제 배포 시 교체 필요)
            
            // 임시로 Ed25519 키 페어 생성 시뮬레이션
            byte[] privateKeyBytes = new byte[32];
            secureRandom.nextBytes(privateKeyBytes);
            
            // 실제로는 Ed25519 키 페어로부터 공개키를 생성하고 Base58 인코딩해야 함
            // 현재는 더미 주소 반환
            String dummyAddress = "Solana_" + System.currentTimeMillis();
            String privateKeyHex = bytesToHex(privateKeyBytes);
            String publicKeyHex = "SolanaPublicKey_" + System.currentTimeMillis();
            
            logger.warn("SOL 주소 생성은 현재 더미 구현입니다. 실제 Solana 라이브러리로 교체 필요");
            logger.info("SOL 주소 생성 완료 (더미): {}", dummyAddress);
            
            return new AddressResult(dummyAddress, privateKeyHex, publicKeyHex);
            
        } catch (Exception e) {
            logger.error("SOL 주소 생성 실패", e);
            throw new RuntimeException("SOL 주소 생성 실패: " + e.getMessage(), e);
        }
    }
    
    /**
     * 코인 타입별 주소 생성
     * @param coinType 코인 타입 (BTC, ETH, TRX, BNB, SOL, USDT_ERC20, USDT_TRC20)
     * @param network 네트워크 (BTC만 사용, 다른 코인은 무시)
     * @return AddressResult
     */
    public static AddressResult generateAddress(String coinType, String network) {
        if (coinType == null || coinType.trim().isEmpty()) {
            throw new IllegalArgumentException("코인 타입이 필요합니다");
        }
        
        String coin = coinType.toUpperCase().trim();
        
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        switch (coin) {
            case "BNB":
            case "BSC":
                return generateBnbAddress();
                
            case "TRX":
            case "TRON":
                return generateTrxAddress();
                
            case "USDT_TRC20":
            case "USDTRC20":
                return generateUsdtTrc20Address();
                
            case "CNM":
            case "CNM_BSC":
                return generateCnmAddress();
                
            default:
                throw new IllegalArgumentException("지원하지 않는 코인 타입: " + coinType + " (지원 코인: USDT_TRC20, TRX, CNM, BNB)");
        }
    }
    
    /**
     * 코인 타입별 주소 생성 (기본 네트워크 사용)
     * @param coinType 코인 타입
     * @return AddressResult
     */
    public static AddressResult generateAddress(String coinType) {
        return generateAddress(coinType, "mainnet");
    }
    
    /**
     * 바이트 배열을 Hex 문자열로 변환
     * @param bytes 바이트 배열
     * @return Hex 문자열
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder result = new StringBuilder();
        for (byte b : bytes) {
            result.append(String.format("%02x", b));
        }
        return result.toString();
    }
}

