package com.brsx.torocus.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 가스비 자동 충전 로그 모델
 */
@Data
public class GasRefillLog {
    private Long id;
    private Long userId;
    private String coinType; // TRX, ETH, BNB, SOL
    private BigDecimal amount; // 충전 금액
    private String fromAddress; // 마스터 가스 지갑 주소
    private String toAddress; // 사용자 지갑 주소
    private String txHash; // 트랜잭션 해시
    private String status; // SUCCESS, FAILED
    private String message; // 로그 메시지
    private Date createdAt;
}

