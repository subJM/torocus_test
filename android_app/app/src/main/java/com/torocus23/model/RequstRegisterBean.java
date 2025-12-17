package com.torocus23.model;

public class RequstRegisterBean {

    /**
     * account : 18888888888
     * smsValidCode : 123456
     * type : 类型,1手机号验证,2邮箱验证
     * password : a1234567
     * nickName : 张三
     */

    private String account;
    private String smsValidCode;
    private int type;
    private String password;
    private String nickName;
    private String inviteCode;

    public String getAccount() {
        return account;
    }

    public void setAccount(String account) {
        this.account = account;
    }

    public String getSmsValidCode() {
        return smsValidCode;
    }

    public void setSmsValidCode(String smsValidCode) {
        this.smsValidCode = smsValidCode;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }
}
