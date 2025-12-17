package com.brsx.torocus.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

@ApiModel(value = "UserDeviceToken", description = "用户设备推送令牌")
public class UserDeviceToken implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("用户ID")
    private Long uid;

    @ApiModelProperty("平台")
    private String platform;

    @ApiModelProperty("令牌")
    private String token;

    @ApiModelProperty("创建时间")
    private Date created;

    @ApiModelProperty("修改时间")
    private Date modified;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUid() { return uid; }
    public void setUid(Long uid) { this.uid = uid; }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public Date getCreated() { return created; }
    public void setCreated(Date created) { this.created = created; }

    public Date getModified() { return modified; }
    public void setModified(Date modified) { this.modified = modified; }
}


