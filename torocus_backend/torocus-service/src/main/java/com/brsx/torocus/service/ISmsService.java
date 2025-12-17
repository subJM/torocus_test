package com.brsx.torocus.service;

/**
 * @author: yl
 * @Description: 短信验证
 * @Date: 2020/7/28 0028 11:27
 */
public interface ISmsService {

    Object sendSmgCode(String account, String areaCode) throws Exception;

    Object validateMsgCode(String account, String code,String type);

    Object findMsgCodeInfo(String account);

    Object validateMsgCode(String phone, String code);

}
