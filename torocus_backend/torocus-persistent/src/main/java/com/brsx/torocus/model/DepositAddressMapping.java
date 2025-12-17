package com.brsx.torocus.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * Hot Wallet 입금 주소 매핑 (외부 주소 -> 사용자)
 */
@Data
public class DepositAddressMapping implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private String coinType;

    /**
     * 외부에서 입금하는 주소(From Address)
     */
    private String externalAddress;

    /**
     * 사용자 지갑 내 잔액을 갱신할 자산 코드 (예: USDT_ERC20, TOROCUS_TRC20)
     */
    private String assetCode;

    private String memo;

    private Integer status;

    private Date created;

    private Date modified;
}

