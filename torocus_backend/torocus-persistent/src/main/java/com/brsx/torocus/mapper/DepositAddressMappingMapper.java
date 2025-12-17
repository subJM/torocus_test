package com.brsx.torocus.mapper;

import com.brsx.torocus.model.DepositAddressMapping;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepositAddressMappingMapper {

    DepositAddressMapping selectById(@Param("id") Long id);

    DepositAddressMapping selectByCoinAndAddress(@Param("coinType") String coinType,
                                                 @Param("externalAddress") String externalAddress);

    List<DepositAddressMapping> selectByUser(@Param("userId") Long userId);

    List<DepositAddressMapping> selectAll();

    int insert(DepositAddressMapping mapping);

    int update(DepositAddressMapping mapping);

    int deleteById(@Param("id") Long id);
}

