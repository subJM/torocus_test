package com.brsx.torocus.model;

import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 用户钱包
 * </p>
 *
 * @author jiaobengg
 * @since 2023-01-17
 */
@Data
public class CgUserWallet implements Serializable {

    private static final long serialVersionUID = 1L;

    public static CgUserWallet create(Long uid,String chainType,String tokenSymbol,BigDecimal walletBalance,
                               String tokenAddress,String tokenPublickey,String tokenPrivatekey){
        CgUserWallet wallet = new CgUserWallet();
        wallet.setUid(uid);
        wallet.setChainType(chainType);
        wallet.setTokenSymbol(tokenSymbol);
        wallet.setWalletBalance(walletBalance);
        wallet.setTokenAddress(tokenAddress);
        wallet.setTokenPublickey(tokenPublickey);
        wallet.setTokenPrivatekey(tokenPrivatekey);
        wallet.setUserType(1);
        wallet.setCreateTime(new Date());
        wallet.setUpdateTime(new Date());
        return wallet;
    }
    /**
     * 地址ID
     */
    @Id
    private Long id;

    /**
     * 用户ID
     */
    private Long uid;

    /**
     * 网络类型(BSC,TRC20,ETH,FIL)
     */
    private String chainType;

    /**
     * 币种简称(BNB,USDT,TRX,ETH等)
     */
    private String tokenSymbol;

    /**
     * 钱包地址
     */
    private String tokenAddress;

    /**
     * 钱包公钥
     */
    private String tokenPublickey;

    /**
     * 钱包私钥
     */
    private String tokenPrivatekey;

    /**
     * 账号类型 1--普通用户,
     */
    private Integer userType;

    /**
     * 总余额
     */
    private BigDecimal walletBalance;

    @Version
    private Integer version;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;

}
