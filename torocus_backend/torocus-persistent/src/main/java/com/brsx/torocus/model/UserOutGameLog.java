package com.brsx.torocus.model;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel(value = "UserOutGameLog", description="用户游戏资产流水")
public class UserOutGameLog implements Serializable {
    private Integer id;
    private Long userId;//用户ID
    private String gameSn;//游戏SN
    private String gmtType;//进 游戏币转Torocus游戏资产，出  Torocus游戏资产转游戏币(IN,OUT)
    private BigDecimal coinForward;//变动前的Torocus游戏币
    private BigDecimal coinBalance;//兑换后的Torocus游戏余额
    private BigDecimal coinAmount;//变动的Torocus游戏资产
    private BigDecimal gameAmount;//变动的游戏币
    private Date createtime;//兑换时间
    private String logNumber;//slot游戏保存的LOG编号

}
