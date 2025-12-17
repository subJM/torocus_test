package com.brsx.torocus.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 用户资产
 * </p>
 *
 * @author jiaobengg
 * @since 2023-02-06
 */
@Data
public class CgUserAssets implements Serializable {

    private static final long serialVersionUID = 1L;

    public static CgUserAssets create(Long userId,BigDecimal recordUsdt,Date createTime,BigDecimal freezeUsdt,BigDecimal iapRechargeAmount,String coinType){
        CgUserAssets assets = new CgUserAssets();
        assets.setUserId(userId);
        assets.setRecordUsdt(recordUsdt);
        assets.setCreateTime(createTime);
        assets.setFreezeUsdt(freezeUsdt);
        assets.setIapRechargeAmount(iapRechargeAmount);
        assets.setCoinType(coinType);
        return assets;
    }
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 资产
     */
    private BigDecimal recordUsdt;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 冻结资产
     */
    private BigDecimal freezeUsdt;

    /**
     * 苹果累计充值金额
     */
    private BigDecimal iapRechargeAmount;

    /**
     * 币种
     */
    private String coinType;

    /**
     * 版本
     */
    @Version
    private Integer version;
}
