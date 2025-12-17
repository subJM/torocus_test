package com.torocus23.model;

public class RequstModifyUserBean {

    /**
     * headimgurl : 路径
     * nickName : 张三
     * sex : 1
     */

    private String headimgurl;
    private String nickName;
    private Integer sex;//1男 0 女 ,
    private Integer age;
    private String signature;

    public String getHeadimgurl() {
        return headimgurl;
    }

    public void setHeadimgurl(String headimgurl) {
        this.headimgurl = headimgurl;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }
}
