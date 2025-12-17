package com.brsx.torocus.model;


import java.io.Serializable;
import java.util.Date;

/**
 * 通用操作日志
 *
 * @author yl
 * @email 1576492213@qq.com
 * @date 2021-01-05 17:28:04
 */
public class CommOperateLog implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     *
     */
    private Long id;
    /**
     * 操作人id
     */
    private String operator;
    
    /**
     * operatorFrom
     */
    private String operatorFrom;
    
    /**
     * ip地址
     */
    private String ip;
    /**
     * api路径
     */
    private String api;
    /**
     * 参数信息
     */
    private String params;
    /**
     * 创建时间
     */
    private Date created;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getApi() {
        return api;
    }

    public void setApi(String api) {
        this.api = api;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

	public String getOperatorFrom() {
		return operatorFrom;
	}

	public void setOperatorFrom(String operatorFrom) {
		this.operatorFrom = operatorFrom;
	}
    
    

}
