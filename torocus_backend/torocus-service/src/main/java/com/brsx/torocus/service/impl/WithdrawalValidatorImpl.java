package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.WithdrawalLimitMapper;
import com.brsx.torocus.model.WithdrawalLimit;
import com.brsx.torocus.service.WithdrawalValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 출금 검증 서비스 구현
 */
@Service
public class WithdrawalValidatorImpl implements WithdrawalValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(WithdrawalValidatorImpl.class);
    
    @Resource
    private WithdrawalLimitMapper withdrawalLimitMapper;
    
    // 기본 일일 한도 (50,000 USDT 상당)
    private static final BigDecimal DEFAULT_DAILY_LIMIT = new BigDecimal("50000");
    
    // 기본 월간 한도 (500,000 USDT 상당)
    private static final BigDecimal DEFAULT_MONTHLY_LIMIT = new BigDecimal("500000");
    
    @Override
    public void validateWithdrawal(Long userId, String coinType, BigDecimal amount) throws Exception {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new Exception("출금 금액은 0보다 커야 합니다.");
        }
        
        // 1. 사용자 출금 한도 조회 (없으면 생성)
        WithdrawalLimit limit = getOrCreateWithdrawalLimit(userId, coinType);
        
        // 2. 일일 한도 체크
        BigDecimal dailyRemaining = limit.getDailyLimit().subtract(limit.getDailyUsed());
        if (amount.compareTo(dailyRemaining) > 0) {
            throw new Exception(String.format(
                "일일 출금 한도 초과. 남은 한도: %s %s",
                dailyRemaining.toPlainString(),
                coinType
            ));
        }
        
        // 3. 월간 한도 체크
        BigDecimal monthlyRemaining = limit.getMonthlyLimit().subtract(limit.getMonthlyUsed());
        if (amount.compareTo(monthlyRemaining) > 0) {
            throw new Exception(String.format(
                "월간 출금 한도 초과. 남은 한도: %s %s",
                monthlyRemaining.toPlainString(),
                coinType
            ));
        }
        
        logger.info("출금 검증 통과 - 사용자: {}, 코인: {}, 금액: {}", userId, coinType, amount);
    }
    
    @Override
    public void updateWithdrawalUsed(Long userId, String coinType, BigDecimal amount) {
        withdrawalLimitMapper.updateDailyUsed(userId, coinType, amount);
        withdrawalLimitMapper.updateMonthlyUsed(userId, coinType, amount);
        logger.info("출금 한도 업데이트 완료 - 사용자: {}, 코인: {}, 금액: {}", userId, coinType, amount);
    }
    
    @Override
    public WithdrawalLimit getWithdrawalLimit(Long userId, String coinType) {
        return getOrCreateWithdrawalLimit(userId, coinType);
    }
    
    /**
     * 출금 한도 조회 또는 생성
     */
    private WithdrawalLimit getOrCreateWithdrawalLimit(Long userId, String coinType) {
        WithdrawalLimit limit = withdrawalLimitMapper.selectByUserIdAndCoinType(userId, coinType);
        
        if (limit == null) {
            // 출금 한도가 없으면 새로 생성
            limit = new WithdrawalLimit();
            limit.setUserId(userId);
            limit.setCoinType(coinType);
            limit.setDailyLimit(DEFAULT_DAILY_LIMIT);
            limit.setDailyUsed(BigDecimal.ZERO);
            limit.setMonthlyLimit(DEFAULT_MONTHLY_LIMIT);
            limit.setMonthlyUsed(BigDecimal.ZERO);
            limit.setLastResetDate(new Date());
            limit.setKycLevel(1); // 기본 KYC 레벨
            
            withdrawalLimitMapper.insert(limit);
            logger.info("새로운 출금 한도 생성 - 사용자: {}, 코인: {}", userId, coinType);
        }
        
        return limit;
    }
    
    /**
     * 매일 자정 일일 한도 리셋 (Cron: 0 0 0 * * ?)
     */
    @Scheduled(cron = "0 0 0 * * ?")
    public void resetDailyLimit() {
        int count = withdrawalLimitMapper.resetDailyLimit();
        logger.info("✅ 일일 출금 한도 리셋 완료 - {} 건", count);
    }
    
    /**
     * 매월 1일 자정 월간 한도 리셋 (Cron: 0 0 0 1 * ?)
     */
    @Scheduled(cron = "0 0 0 1 * ?")
    public void resetMonthlyLimit() {
        int count = withdrawalLimitMapper.resetMonthlyLimit();
        logger.info("✅ 월간 출금 한도 리셋 완료 - {} 건", count);
    }
}

