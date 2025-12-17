package com.brsx.torocus.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * @ClassName: SysFileRule
 * @Author: yl
 * @CreateTime: 2020/7/29 0029 11:39
 * @Description:
 */
@ApiModel(value = "SysFileRule", description="上传文件规则")
public class SysFileRule implements Serializable {
    private static final long serialVersionUID = 1841931682415051056L;

    /**
     * 主键
     */
    @ApiModelProperty(value="主键", name="id")
    private Long id;
    /**
     * 约定的规则编码
     */
    @ApiModelProperty(value="约定的规则编码", name="ruleCode")
    private String ruleCode;
    /**
     * 模块编码 如商品:product
     */
    @ApiModelProperty(value="模块编码 如商品:product", name="moduleName")
    private String moduleName;
    /**
     * 存储路径,默认为项目配置根路径,
     */
    @ApiModelProperty(value="存储路径,默认为项目配置根路径,", name="path")
    private String path;
    /**
     * 最小高 -1不限
     */
    @ApiModelProperty(value="最小高 -1不限", name="minHeight")
    private Integer minHeight;
    /**
     * 最大高 -1不限
     */
    @ApiModelProperty(value="最大高 -1不限", name="maxHeight")
    private Integer maxHeight;
    /**
     * 最小宽 -1不限
     */
    @ApiModelProperty(value="最小宽 -1不限", name="minWidth")
    private Integer minWidth;
    /**
     * 最大宽 -1不限
     */
    @ApiModelProperty(value="最大宽 -1不限", name="maxWidth")
    private Integer maxWidth;
    /**
     * 最小容量，单位kb -1不限
     */
    @ApiModelProperty(value="最小容量，单位kb -1不限", name="minSize")
    private Integer minSize;
    /**
     * 最大容量，单位kb -1不限
     */
    @ApiModelProperty(value="最大容量，单位kb -1不限", name="maxSize")
    private Integer maxSize;
    /**
     * 宽比例 -1不限
     */
    @ApiModelProperty(value="宽比例 -1不限", name="widthRate")
    private Integer widthRate;
    /**
     * 高度比例 -1不限
     */
    @ApiModelProperty(value="高度比例 -1不限", name="heightRate")
    private Integer heightRate;
    /**
     * 支持的后缀名 多个后缀名用"|"分隔
     */
    @ApiModelProperty(value="支持的后缀名 多个后缀名用'|'分隔", name="supportSuffix")
    private String supportSuffix;
    /**
     * 备注
     */
    @ApiModelProperty(value="备注", name="remark")
    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleCode() {
        return ruleCode;
    }

    public void setRuleCode(String ruleCode) {
        this.ruleCode = ruleCode;
    }

    public String getModuleName() {
        return moduleName;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Integer getMinHeight() {
        return minHeight;
    }

    public void setMinHeight(Integer minHeight) {
        this.minHeight = minHeight;
    }

    public Integer getMaxHeight() {
        return maxHeight;
    }

    public void setMaxHeight(Integer maxHeight) {
        this.maxHeight = maxHeight;
    }

    public Integer getMinWidth() {
        return minWidth;
    }

    public void setMinWidth(Integer minWidth) {
        this.minWidth = minWidth;
    }

    public Integer getMaxWidth() {
        return maxWidth;
    }

    public void setMaxWidth(Integer maxWidth) {
        this.maxWidth = maxWidth;
    }

    public Integer getMinSize() {
        return minSize;
    }

    public void setMinSize(Integer minSize) {
        this.minSize = minSize;
    }

    public Integer getMaxSize() {
        return maxSize;
    }

    public void setMaxSize(Integer maxSize) {
        this.maxSize = maxSize;
    }

    public Integer getWidthRate() {
        return widthRate;
    }

    public void setWidthRate(Integer widthRate) {
        this.widthRate = widthRate;
    }

    public Integer getHeightRate() {
        return heightRate;
    }

    public void setHeightRate(Integer heightRate) {
        this.heightRate = heightRate;
    }

    public String getSupportSuffix() {
        return supportSuffix;
    }

    public void setSupportSuffix(String supportSuffix) {
        this.supportSuffix = supportSuffix;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
