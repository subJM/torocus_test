package com.brsx.torocus.model;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Hot Wallet 입금 트랜잭션 로그
 */
@Data
public class HotWalletDepositLog implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String coinType;

    private String txHash;

    private String fromAddress;

    private String toAddress;

    private BigDecimal amount;

    private Long blockNumber;

    private Long userId;

    private String status; // pending, matched, credited, ignored

    private String memo;

    private String rawPayload;

    private Date created;

    private Date updated;
}

