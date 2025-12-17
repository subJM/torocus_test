package com.brsx.torocus.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;

import java.io.Serializable;
import java.util.Date;

@Data
public class TfUserWalletGenerate  implements Serializable {
    /**  */
    @Id
    @ApiModelProperty(name = "",notes = "")
    private Integer id ;
    private Long userId;
    /**  */
    @ApiModelProperty(name = "",notes = "")
    private Date createTime ;
    @ApiModelProperty(name = "",notes = "")
    private String createBy ;
    @ApiModelProperty(name = "",notes = "")
    private String updateBy ;
    /**  */
    @ApiModelProperty(name = "",notes = "")
    private Date updateTime ;
    /**  */
    @ApiModelProperty(name = "",notes = "")
    private Integer vaild ;
    /** 币种 */
    @ApiModelProperty(name = "币种",notes = "")
    private String bitName ;
    /** 地址 */
    @ApiModelProperty(name = "地址",notes = "")
    private String address ;
    /** 公钥 */
    @ApiModelProperty(name = "公钥",notes = "")
    private String publicKey ;
    /** 私钥 */
    @ApiModelProperty(name = "私钥",notes = "")
    private String privateKey ;
    /** 密码 */
    @ApiModelProperty(name = "密码",notes = "")
    private String password ;
    /** 名称 */
    @ApiModelProperty(name = "名称",notes = "")
    private String name ;
    /** 助记词 */
    @ApiModelProperty(name = "助记词",notes = "")
    private String words ;
}
