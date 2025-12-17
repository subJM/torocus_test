package com.brsx.torocus.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Hot Wallet 정보 엔티티
 */
@Data
@ApiModel(value = "HotWallet", description = "플랫폼 중앙화 지갑 정보")
public class HotWallet implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("Primary Key")
    private Long id;

    @ApiModelProperty("코인 타입 (BTC, ETH, TRX, BNB, SOL, USDT_ERC20, USDT_TRC20)")
    private String coinType;

    @ApiModelProperty("Hot Wallet 주소")
    private String address;

    @ApiModelProperty("퍼블릭 키")
    private String publicKey;

    @ApiModelProperty("AES 암호화된 프라이빗 키")
    private String privateKeyEncrypted;

    @ApiModelProperty("비고 / 메모")
    private String memo;

    @ApiModelProperty("Hot Wallet 온체인 잔액 캐시 (선택)")
    private BigDecimal balance;

    @ApiModelProperty("상태 (1=활성, 0=비활성)")
    private Integer status;

    @ApiModelProperty("생성일")
    private Date created;

    @ApiModelProperty("수정일")
    private Date modified;
}

