package com.brsx.torocus.common.util;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.model.OutFreeloginAuthcode;
import com.brsx.torocus.model.OutToken;

import java.util.Calendar;
import java.util.Date;
import java.util.UUID;

/**
 * 描述: 外部api工具类
 * @author colonel_zhou
 * 2020-12-29 17:59:50 
 * @name:OutApiUtil
 */
public class OutApiUtil {

	/**
	 * 创建免密登录授权码
	 * @param gsn
	 * @param gameId
	 * @return
	 */
	public static OutFreeloginAuthcode createOutFreeLoginAuthCode(String gsn,Long gameId,Long userId){
		OutFreeloginAuthcode authcode = new OutFreeloginAuthcode();
		String tokenStr = UUID.randomUUID().toString().replace("-", "");
		
		authcode.setToken(tokenStr);
        authcode.setGmtCreate(new Date());
        authcode.setGmtModified(new Date());
        authcode.setStatus(1);

        Calendar expire = Calendar.getInstance();
        expire.add(Calendar.MINUTE, 15);
        authcode.setExpireTime(expire.getTime());


        JSONObject infos = new JSONObject();

        infos.put("gameId", gameId);
        infos.put("userId", userId);
        infos.put("gameSn", gsn);

        authcode.setInfos(JSONObject.toJSONString(infos));
		
		return authcode;
	}
	
	/**
	 * 创建外部 token 对象
	 * @param gsn
	 * @param gameId
	 * @param userId
	 * @return
	 */
	public static OutToken createOutToken(String gsn,Long gameId,Long userId) {
		
		String tokenStr = UUID.randomUUID().toString().replace("-", "");
		
		OutToken token = new OutToken();
        token.setToken(tokenStr);
        token.setGmtCreate(new Date());
        token.setGmtModified(new Date());

        Calendar expire = Calendar.getInstance();
        expire.add(Calendar.HOUR_OF_DAY, 4);
        token.setExpireTime(expire.getTime());
        
        JSONObject infos = new JSONObject();

        infos.put("gameId", gameId);
        infos.put("userId", userId);
        infos.put("gameSn", gsn);

        token.setInfos(JSONObject.toJSONString(infos));
        
        return token;
	}
}
