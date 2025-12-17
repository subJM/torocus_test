package com.brsx.torocus.common.util;

import com.brsx.torocus.model.FeeConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 수수료 계산 유틸리티
 * - 고정 수수료, 비율 수수료, 하이브리드 수수료 지원
 */
public class FeeCalculator {

    /**
     * 하이브리드 수수료 계산 (고정 + 비율 중 큰 값, 최소/최대 범위 적용)
     * 
     * @param amount 출금 금액
     * @param config 수수료 설정
     * @return 계산된 수수료
     */
    public static BigDecimal calculateHybridFee(BigDecimal amount, FeeConfig config) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("출금 금액은 0보다 커야 합니다.");
        }
        
        if (config == null) {
            throw new IllegalArgumentException("수수료 설정이 없습니다.");
        }
        
        BigDecimal fixedFee = config.getFixedFee() != null ? config.getFixedFee() : BigDecimal.ZERO;
        BigDecimal rateFee = config.getRateFee() != null ? config.getRateFee() : BigDecimal.ZERO;
        BigDecimal minFee = config.getMinFee() != null ? config.getMinFee() : BigDecimal.ZERO;
        BigDecimal maxFee = config.getMaxFee() != null ? config.getMaxFee() : BigDecimal.ZERO;
        
        // 1. 고정 수수료
        BigDecimal calculatedFixedFee = fixedFee;
        
        // 2. 비율 수수료 (amount * rate)
        BigDecimal calculatedRateFee = amount.multiply(rateFee).setScale(8, RoundingMode.HALF_UP);
        
        // 3. 둘 중 큰 값 선택
        BigDecimal totalFee = calculatedFixedFee.max(calculatedRateFee);
        
        // 4. 최소 수수료 적용
        if (minFee.compareTo(BigDecimal.ZERO) > 0) {
            totalFee = totalFee.max(minFee);
        }
        
        // 5. 최대 수수료 적용
        if (maxFee.compareTo(BigDecimal.ZERO) > 0) {
            totalFee = totalFee.min(maxFee);
        }
        
        return totalFee.setScale(8, RoundingMode.HALF_UP);
    }
    
    /**
     * 고정 수수료 계산
     * 
     * @param config 수수료 설정
     * @return 고정 수수료
     */
    public static BigDecimal calculateFixedFee(FeeConfig config) {
        if (config == null || config.getFixedFee() == null) {
            return BigDecimal.ZERO;
        }
        return config.getFixedFee().setScale(8, RoundingMode.HALF_UP);
    }
    
    /**
     * 비율 수수료 계산
     * 
     * @param amount 출금 금액
     * @param config 수수료 설정
     * @return 비율 수수료
     */
    public static BigDecimal calculateRateFee(BigDecimal amount, FeeConfig config) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("출금 금액은 0보다 커야 합니다.");
        }
        
        if (config == null || config.getRateFee() == null) {
            return BigDecimal.ZERO;
        }
        
        return amount.multiply(config.getRateFee()).setScale(8, RoundingMode.HALF_UP);
    }
    
    /**
     * 실제 수령 금액 계산 (출금 금액 - 수수료)
     * 
     * @param amount 출금 금액
     * @param fee 수수료
     * @return 실제 수령 금액
     */
    public static BigDecimal calculateNetAmount(BigDecimal amount, BigDecimal fee) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("출금 금액은 0보다 커야 합니다.");
        }
        
        if (fee == null) {
            fee = BigDecimal.ZERO;
        }
        
        BigDecimal netAmount = amount.subtract(fee);
        
        if (netAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("수수료를 제외한 금액이 0 이하입니다.");
        }
        
        return netAmount.setScale(8, RoundingMode.HALF_UP);
    }
    
    /**
     * 수수료 계산 예시 출력 (디버그용)
     */
    public static void printFeeExample() {
        FeeConfig config = new FeeConfig();
        config.setCoinType("USDT_TRC20");
        config.setFixedFee(new BigDecimal("1.00"));
        config.setRateFee(new BigDecimal("0.005")); // 0.5%
        config.setMinFee(new BigDecimal("1.00"));
        config.setMaxFee(new BigDecimal("10.00"));
        
        // 예시 1: 100 USDT 출금
        BigDecimal amount1 = new BigDecimal("100");
        BigDecimal fee1 = calculateHybridFee(amount1, config);
        System.out.println("100 USDT 출금 시 수수료: " + fee1 + " USDT (고정 1.00 vs 비율 0.50 → max = 1.00)");
        
        // 예시 2: 10,000 USDT 출금
        BigDecimal amount2 = new BigDecimal("10000");
        BigDecimal fee2 = calculateHybridFee(amount2, config);
        System.out.println("10,000 USDT 출금 시 수수료: " + fee2 + " USDT (고정 1.00 vs 비율 50.00 → max = 10.00)");
        
        // 예시 3: 50 USDT 출금
        BigDecimal amount3 = new BigDecimal("50");
        BigDecimal fee3 = calculateHybridFee(amount3, config);
        System.out.println("50 USDT 출금 시 수수료: " + fee3 + " USDT (고정 1.00 vs 비율 0.25 → max = 1.00)");
    }
}
