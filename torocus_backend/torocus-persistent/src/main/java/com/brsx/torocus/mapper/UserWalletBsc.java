package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserWallet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * BSC钱包操作
 */
@Mapper
public interface UserWalletBsc {

    /**
     * 根据BSC钱包查询用户信息
     * @param address
     * @return
     */
    UserWallet selectByAddress(@Param("address") String address);
    UserWallet selectByAddressTrc20(@Param("address") String address);

    /**
     * 修改钱包余额信息
     * @param id
     * @param amount
     * @return
     */
    int updateWallet(@Param("id") Long id, @Param("amount") BigDecimal amount);

    /**
     * 新增BSC区块拉取记录
     * @param hash
     * @param to
     * @param from
     * @param blockNumber
     * @param amount
     * @return
     */
    int insertBscWalletLog(@Param("hash") String hash, @Param("to") String to, @Param("from") String from, @Param("blockNumber") BigInteger blockNumber, @Param("amount") BigDecimal amount);
    int insertEvcWalletLog(@Param("hash") String hash, @Param("to") String to, @Param("from") String from, @Param("blockNumber") BigInteger blockNumber, @Param("amount") BigDecimal amount);

    /**
     * 根据HASH查询该记录是否存在
     * @param hash
     */
    Integer selectBscWalletByHash(@Param("hash") String hash);
    Integer selectEvcWalletByHash(@Param("hash") String hash);

    /**
     * 获取初始化的区块高度
     * @return
     */
    BigInteger bscBlockNumber();
}
