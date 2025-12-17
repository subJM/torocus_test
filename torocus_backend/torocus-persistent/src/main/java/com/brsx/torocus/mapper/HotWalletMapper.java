package com.brsx.torocus.mapper;

import com.brsx.torocus.model.HotWallet;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Hot Wallet 관리 Mapper
 */
public interface HotWalletMapper {

    HotWallet selectById(@Param("id") Long id);

    HotWallet selectByCoinType(@Param("coinType") String coinType);

    List<HotWallet> selectAll();

    int insert(HotWallet hotWallet);

    int update(HotWallet hotWallet);
}

