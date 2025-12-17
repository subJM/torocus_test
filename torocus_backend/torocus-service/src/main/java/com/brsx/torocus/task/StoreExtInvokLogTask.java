package com.brsx.torocus.task;

import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.util.IPAddUtil;
import com.brsx.torocus.mapper.OutCallServerLogMapper;
import com.brsx.torocus.mapper.OutGameMapper;
import com.brsx.torocus.mapper.OutTokenMapper;
import com.brsx.torocus.model.OutCallServerLog;
import com.brsx.torocus.model.OutGame;
import com.brsx.torocus.model.OutToken;

/**
 * 描述:记录日志异步任务
 * @author colonel_zhou
 * 2020 年 上午11:23:32
 * @name:StoreExtInvokLogTask
 */
public class StoreExtInvokLogTask implements Runnable {
	
	private Logger logger = LoggerFactory.getLogger(StoreExtInvokLogTask.class);
	
	private HttpServletRequest request;
	private OutCallServerLogMapper outCallServerLogMapper;
	private OutTokenMapper outTokenMapper;
	private OutGameMapper outGameMapper;
	private String bodyStr;
	
	
	public StoreExtInvokLogTask(HttpServletRequest request, 
			                    OutCallServerLogMapper outCallServerLogMapper,
			                    OutTokenMapper outTokenMapper,
			                    OutGameMapper outGameMapper,
			                    String bodyStr) {
		super();
		this.request = request;
		this.outCallServerLogMapper = outCallServerLogMapper;
		this.outTokenMapper = outTokenMapper;
		this.outGameMapper = outGameMapper;
		this.bodyStr = bodyStr;
	}

	@Override
	public void run() {
		
		try {
			//获取全部参数
			Enumeration<String> pnames = request.getParameterNames();
			Map<String, String> paramMap = new HashMap<String,String>(32);
			while (pnames.hasMoreElements()) {
				String pname = pnames.nextElement();
				String value = request.getParameter(pname);
				if (value != null && !"".equals(value)) {
					paramMap.put(pname, value);
				}
			}
			
			//记录开放服务调用日志
			OutCallServerLog openServerLog = new OutCallServerLog();
			Date nowTime = new Date();
			openServerLog.setReqIp(IPAddUtil.getIpAddress(request));
			openServerLog.setGmtCreate(nowTime);
			openServerLog.setReqParamInfo(JSONObject.toJSONString(paramMap));
			openServerLog.setTargetUrl(request.getRequestURI());
			
			openServerLog.setGameId(-1l);
			openServerLog.setUserId("-1");
			openServerLog.setGameSn("-1");
			
			String token = request.getParameter("token");
			
			Map<String, Object> queryMap = new HashMap<String,Object>();
			
			if (StringUtils.isNoneBlank(token)) {
				
				queryMap.put("token", token);
				List<OutToken> selectByMap = outTokenMapper.selectByMap(queryMap);
				if (!selectByMap.isEmpty()) {					
					JSONObject tokenInfo = JSONObject.parseObject(selectByMap.get(0).getInfos());
					Long gameId = tokenInfo.getLong("gameId");
					String userId = tokenInfo.getString("userId");
					String gsn = tokenInfo.getString("gameSn");
					openServerLog.setGameId(gameId);
					openServerLog.setUserId(userId);
					openServerLog.setGameSn(gsn);
				}
			}else {
				String gsn = request.getParameter("gsn");
				String account = request.getParameter("account");
				String uid = request.getParameter("uid");
				
				if (StringUtils.isNoneBlank(gsn)) {
					
					openServerLog.setGameSn(gsn);
					
					queryMap.clear();
					queryMap.put("sn", gsn);
					List<OutGame> selectByMap = outGameMapper.selectByMap(queryMap);
					if (!selectByMap.isEmpty()) {
						openServerLog.setGameId(selectByMap.get(0).getId());
					}
				}
				if (StringUtils.isNoneBlank(uid)) {
					openServerLog.setUserId(uid);
				}
				if (StringUtils.isNoneBlank(account)) {
					openServerLog.setUserId(account);
				}
			}
			if (StringUtils.isNotBlank(bodyStr)) {
				JSONObject param = JSONObject.parseObject(bodyStr);

	            token = param.getString("token");
	            queryMap.put("token", token);
	            
	            List<OutToken> selectByMap = outTokenMapper.selectByMap(queryMap);
				if (!selectByMap.isEmpty()) {					
					JSONObject tokenInfo = JSONObject.parseObject(selectByMap.get(0).getInfos());
					Long gameId = tokenInfo.getLong("gameId");
					String userId = tokenInfo.getString("userId");
					String gsn = tokenInfo.getString("gameSn");
					openServerLog.setGameId(gameId);
					openServerLog.setUserId(userId);
					openServerLog.setGameSn(gsn);
				}
	            
				openServerLog.setReqParamInfo(bodyStr);
			}
			outCallServerLogMapper.create(openServerLog);
		} catch (Exception e) {
			logger.error(">>>>>>>记录日志异步任务 失败", e);
		}
		
	}

}
