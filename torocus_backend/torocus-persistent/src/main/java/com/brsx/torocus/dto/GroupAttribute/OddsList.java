package com.brsx.torocus.dto.GroupAttribute;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

@ApiModel(value = "OddsList", description="雷红包个数对应赔付倍数")
public class OddsList {

    @ApiModelProperty(value="描述", name="desc")
    private String desc;

    @ApiModelProperty(value="赔付倍数", name="odds")
    private BigDecimal odds;

    @ApiModelProperty(value="雷红包个数", name="thunNum")
    private Integer thunNum;

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public BigDecimal getOdds() {
        return odds;
    }

    public void setOdds(BigDecimal odds) {
        this.odds = odds;
    }

    public Integer getThunNum() {
        return thunNum;
    }

    public void setThunNum(Integer thunNum) {
        this.thunNum = thunNum;
    }
}
