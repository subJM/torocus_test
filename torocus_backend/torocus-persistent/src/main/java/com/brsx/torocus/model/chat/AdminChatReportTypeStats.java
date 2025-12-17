package com.brsx.torocus.model.chat;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

@ApiModel(value = "AdminChatReportTypeStats", description = "신고 유형별 통계")
public class AdminChatReportTypeStats implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "신고 사유")
    private String reason;

    @ApiModelProperty(value = "신고 수")
    private Long count;

    @ApiModelProperty(value = "처리된 수")
    private Long resolvedCount;

    @ApiModelProperty(value = "처리율 (%)")
    private Double resolutionRate;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }

    public Long getResolvedCount() {
        return resolvedCount;
    }

    public void setResolvedCount(Long resolvedCount) {
        this.resolvedCount = resolvedCount;
    }

    public Double getResolutionRate() {
        return resolutionRate;
    }

    public void setResolutionRate(Double resolutionRate) {
        this.resolutionRate = resolutionRate;
    }
}

