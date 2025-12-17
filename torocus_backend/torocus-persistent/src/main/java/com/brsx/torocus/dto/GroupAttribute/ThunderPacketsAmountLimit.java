package com.brsx.torocus.dto.GroupAttribute;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "GroupAttributeDto", description="群属性")
public class ThunderPacketsAmountLimit {

    @ApiModelProperty(value="最大值", name="max")
    private Integer max;

    @ApiModelProperty(value="最小值", name="min")
    private Integer min;

    public Integer getMax() {
        return max;
    }

    public void setMax(Integer max) {
        this.max = max;
    }

    public Integer getMin() {
        return min;
    }

    public void setMin(Integer min) {
        this.min = min;
    }
}
