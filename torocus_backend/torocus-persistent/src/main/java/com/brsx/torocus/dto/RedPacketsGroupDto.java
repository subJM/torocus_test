package com.brsx.torocus.dto;

import com.brsx.torocus.model.RedPacketsGroup;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @ClassName: RedPacketsGroupDto
 * @Author: yl
 * @CreateTime: 2020/8/3 0003 14:41
 * @Description:
 */
public class RedPacketsGroupDto extends RedPacketsGroup implements Serializable {
    private static final long serialVersionUID = 3562157371245374204L;
    @ApiModelProperty(value = "名称", name = "name")
    private String name;
    @ApiModelProperty(value = "是否踩雷 0否  1是", name = "isStepOnThunder")
    private Integer isStepOnThunder;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public Integer getIsStepOnThunder() {
        return isStepOnThunder;
    }

    public void setIsStepOnThunder(Integer isStepOnThunder) {
        this.isStepOnThunder = isStepOnThunder;
    }
}
