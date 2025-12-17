package com.brsx.torocus.model;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 코인별 수수료 설정 모델
 */
@Data
public class FeeConfig {
    private Long id;
    private String coinType; // USDT_TRC20, TRX, ETH, BTC, BNB, SOL
    private String feeType; // fixed, rate, hybrid
    private BigDecimal fixedFee; // 고정 수수료
    private BigDecimal rateFee; // 비율 수수료 (0.005 = 0.5%)
    private BigDecimal minFee; // 최소 수수료
    private BigDecimal maxFee; // 최대 수수료
    private BigDecimal gasRefillAmount; // 가스비 자동 충전 금액
    private BigDecimal gasMinThreshold; // 가스비 최소 임계값
    private Integer enabled; // 활성화 여부 (1: 활성, 0: 비활성)
    private Date createdAt;
    private Date updatedAt;
}
