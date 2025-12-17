package com.brsx.torocus.service;

import com.brsx.torocus.model.WithdrawalLimit;

import java.math.BigDecimal;

/**
 * 출금 검증 서비스 인터페이스
 */
public interface WithdrawalValidator {
    
    /**
     * 출금 가능 여부 검증 (한도 체크)
     * @param userId 사용자 ID
     * @param coinType 코인 타입
     * @param amount 출금 금액
     * @throws Exception 한도 초과 시 예외 발생
     */
    void validateWithdrawal(Long userId, String coinType, BigDecimal amount) throws Exception;
    
    /**
     * 출금 후 한도 업데이트
     * @param userId 사용자 ID
     * @param coinType 코인 타입
     * @param amount 출금 금액
     */
    void updateWithdrawalUsed(Long userId, String coinType, BigDecimal amount);
    
    /**
     * 사용자의 출금 한도 조회
     * @param userId 사용자 ID
     * @param coinType 코인 타입
     * @return 출금 한도 정보
     */
    WithdrawalLimit getWithdrawalLimit(Long userId, String coinType);
}

