package com.brsx.torocus.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: UserWalletLogDto
 * @Author: yl
 * @CreateTime: 2021/4/9 0009 14:18
 * @Description: //TODO
 * @Version: 1.0
 */
public class UserWalletLogDto implements Serializable {
    private static final long serialVersionUID = 7097462457694868607L;

    private Long id;
    private String phone;
    private String type;
    private String amount;
    private Date created;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }
}
