package com.brsx.torocus.model;


import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


@Data
public class UserWalletBittsLogSguo implements Serializable {
    private BigDecimal bitAmount;
    private Date created;
    private Integer status;
}
