package com.brsx.torocus.mapper;

import com.brsx.torocus.model.WithdrawalLimit;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;

/**
 * 출금 한도 Mapper
 */
@Mapper
public interface WithdrawalLimitMapper {
    
    /**
     * 사용자 ID와 코인 타입으로 조회
     * @param userId 사용자 ID
     * @param coinType 코인 타입
     * @return 출금 한도
     */
    WithdrawalLimit selectByUserIdAndCoinType(@Param("userId") Long userId, @Param("coinType") String coinType);
    
    /**
     * 일일 사용 금액 업데이트
     * @param userId 사용자 ID
     * @param coinType 코인 타입
     * @param amount 증가 금액
     * @return 업데이트된 행 수
     */
    int updateDailyUsed(@Param("userId") Long userId, @Param("coinType") String coinType, @Param("amount") BigDecimal amount);
    
    /**
     * 월간 사용 금액 업데이트
     * @param userId 사용자 ID
     * @param coinType 코인 타입
     * @param amount 증가 금액
     * @return 업데이트된 행 수
     */
    int updateMonthlyUsed(@Param("userId") Long userId, @Param("coinType") String coinType, @Param("amount") BigDecimal amount);
    
    /**
     * 일일 한도 리셋 (매일 자정 스케줄러)
     * @return 업데이트된 행 수
     */
    int resetDailyLimit();
    
    /**
     * 월간 한도 리셋 (매월 1일 스케줄러)
     * @return 업데이트된 행 수
     */
    int resetMonthlyLimit();
    
    /**
     * 출금 한도 삽입 (초기 생성)
     * @param withdrawalLimit 출금 한도
     * @return 삽입된 행 수
     */
    int insert(WithdrawalLimit withdrawalLimit);
}

