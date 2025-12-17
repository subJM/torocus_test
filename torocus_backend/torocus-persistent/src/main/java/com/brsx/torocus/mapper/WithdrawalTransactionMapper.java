package com.brsx.torocus.mapper;

import com.brsx.torocus.model.WithdrawalTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 출금 트랜잭션 Mapper
 */
@Mapper
public interface WithdrawalTransactionMapper {
    WithdrawalTransaction selectById(@Param("id") Long id);
    
    /**
     * 출금 트랜잭션 삽입
     * @param transaction 출금 트랜잭션
     * @return 삽입된 행 수
     */
    int insert(WithdrawalTransaction transaction);
    
    /**
     * 상태별 트랜잭션 조회
     * @param status 상태 (pending, processing, confirming, confirmed, failed)
     * @return 트랜잭션 목록
     */
    List<WithdrawalTransaction> selectByStatus(@Param("status") String status);
    
    /**
     * 트랜잭션 업데이트
     * @param transaction 출금 트랜잭션
     * @return 업데이트된 행 수
     */
    int updateByPrimaryKey(WithdrawalTransaction transaction);
}

