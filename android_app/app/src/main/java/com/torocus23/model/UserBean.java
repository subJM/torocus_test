package com.torocus23.model;

import java.io.Serializable;

public class UserBean implements Serializable {

    /**
     * age : 0
     * created : 2020-07-29T01:52:16.796Z
     * email : string
     * headimgurl : string
     * id : 0
     * inviteCode : string
     * isDelete : 0
     * lastLoginIp : string
     * lastLoginTime : 2020-07-29T01:52:16.796Z
     * modifyed : 2020-07-29T01:52:16.796Z
     * nickName : string
     * password : string
     * payPassword : string
     * phone : 0
     * realName : string
     * regIp : string
     * sex : 0
     * signature : string
     * source : 0
     * status : 0
     */

    private Integer age;
    private String created;
    private String email;
    private String headimgurl;
    private String id;
    private String inviteCode;
    private int isDelete;
    private String modifyed;
    private String nickName;
    private String phone;
    private String realName;
    private int sex;
    private String signature;
    private int source;
    private int status;
    private String sessionId;
    private String payPassword;
    private String gameBalance;
    private String torocusBalance;
    private String proceeds;
    private String rebateBalance;

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getCreated() {
        return created;
    }

    public void setCreated(String created) {
        this.created = created;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInviteCode() {
        return inviteCode;
    }

    public void setInviteCode(String inviteCode) {
        this.inviteCode = inviteCode;
    }

    public int getIsDelete() {
        return isDelete;
    }

    public void setIsDelete(int isDelete) {
        this.isDelete = isDelete;
    }


    public String getModifyed() {
        return modifyed;
    }

    public void setModifyed(String modifyed) {
        this.modifyed = modifyed;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public int getSex() {
        return sex;
    }

    public void setSex(int sex) {
        this.sex = sex;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public int getSource() {
        return source;
    }

    public void setSource(int source) {
        this.source = source;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getPayPassword() {
        return payPassword;
    }

    public void setPayPassword(String payPassword) {
        this.payPassword = payPassword;
    }

    public String getGameBalance() {
        return gameBalance;
    }

    public void setGameBalance(String gameBalance) {
        this.gameBalance = gameBalance;
    }

    public String getTorocusBalance() {
        return torocusBalance;
    }

    public void setTorocusBalance(String torocusBalance) {
        this.torocusBalance = torocusBalance;
    }

    public String getProceeds() {
        return proceeds;
    }

    public void setProceeds(String proceeds) {
        this.proceeds = proceeds;
    }

    public String getRebateBalance() {
        return rebateBalance;
    }

    public void setRebateBalance(String rebateBalance) {
        this.rebateBalance = rebateBalance;
    }
}
