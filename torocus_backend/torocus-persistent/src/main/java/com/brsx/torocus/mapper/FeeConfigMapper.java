package com.brsx.torocus.mapper;

import com.brsx.torocus.model.FeeConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 수수료 설정 Mapper
 */
@Mapper
public interface FeeConfigMapper {
    
    /**
     * 코인 타입별 수수료 설정 조회
     * @param coinType 코인 타입 (USDT_TRC20, TRX, ETH, BTC, BNB, SOL)
     * @return 수수료 설정
     */
    FeeConfig selectByCoinType(@Param("coinType") String coinType);
    
    /**
     * 수수료 설정 업데이트
     * @param feeConfig 수수료 설정
     * @return 업데이트된 행 수
     */
    int updateByPrimaryKey(FeeConfig feeConfig);
    
    /**
     * 수수료 설정 삽입
     * @param feeConfig 수수료 설정
     * @return 삽입된 행 수
     */
    int insert(FeeConfig feeConfig);
}

