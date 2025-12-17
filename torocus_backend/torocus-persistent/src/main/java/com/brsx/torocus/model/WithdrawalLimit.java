package com.brsx.torocus.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 사용자별 출금 한도 모델
 */
@Data
public class WithdrawalLimit {
    private Long id;
    private Long userId;
    private String coinType;
    private BigDecimal dailyLimit; // 일일 출금 한도
    private BigDecimal dailyUsed; // 일일 사용 금액
    private BigDecimal monthlyLimit; // 월간 출금 한도
    private BigDecimal monthlyUsed; // 월간 사용 금액
    private Date lastResetDate; // 마지막 리셋 날짜
    private Integer kycLevel; // KYC 레벨 (1: 기본, 2: 중급, 3: 고급)
    private Date createdAt;
    private Date updatedAt;
}
