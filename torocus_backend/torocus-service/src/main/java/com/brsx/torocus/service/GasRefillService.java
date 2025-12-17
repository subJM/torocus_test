package com.brsx.torocus.service;

import java.math.BigDecimal;

/**
 * 가스비 자동 충전 서비스 인터페이스
 */
public interface GasRefillService {
    
    /**
     * TRX 가스비 자동 충전
     * @param userId 사용자 ID
     * @param userAddress 사용자 TRX 주소
     * @return 충전 성공 여부
     */
    boolean refillTrxGas(Long userId, String userAddress);
    
    /**
     * ETH 가스비 자동 충전
     * @param userId 사용자 ID
     * @param userAddress 사용자 ETH 주소
     * @return 충전 성공 여부
     */
    boolean refillEthGas(Long userId, String userAddress);
    
    /**
     * BNB 가스비 자동 충전
     * @param userId 사용자 ID
     * @param userAddress 사용자 BNB 주소
     * @return 충전 성공 여부
     */
    boolean refillBnbGas(Long userId, String userAddress);
    
    /**
     * SOL 가스비 자동 충전
     * @param userId 사용자 ID
     * @param userAddress 사용자 SOL 주소
     * @return 충전 성공 여부
     */
    boolean refillSolGas(Long userId, String userAddress);
    
    /**
     * 마스터 지갑 잔고 부족 알림
     * @param coinType 코인 타입
     * @param currentBalance 현재 잔고
     */
    void sendLowBalanceAlert(String coinType, BigDecimal currentBalance);
}

