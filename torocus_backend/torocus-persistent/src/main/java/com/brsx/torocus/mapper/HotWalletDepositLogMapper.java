package com.brsx.torocus.mapper;

import com.brsx.torocus.model.HotWalletDepositLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface HotWalletDepositLogMapper {

    HotWalletDepositLog selectById(@Param("id") Long id);

    HotWalletDepositLog selectByCoinAndHash(@Param("coinType") String coinType,
                                            @Param("txHash") String txHash);

    List<HotWalletDepositLog> selectPending();

    int insert(HotWalletDepositLog log);

    int update(HotWalletDepositLog log);
}

