package com.brsx.torocus.mapper;

import com.brsx.torocus.model.GasRefillLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 가스비 충전 로그 Mapper
 */
@Mapper
public interface GasRefillLogMapper {
    
    /**
     * 가스비 충전 로그 삽입
     * @param gasRefillLog 가스비 충전 로그
     * @return 삽입된 행 수
     */
    int insert(GasRefillLog gasRefillLog);
}

