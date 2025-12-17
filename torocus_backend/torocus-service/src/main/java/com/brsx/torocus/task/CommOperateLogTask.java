package com.brsx.torocus.task;


import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Date;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.resource.PcSessionResource;
import com.brsx.torocus.common.util.AppUtil;
import com.brsx.torocus.mapper.CommOperateLogMapper;
import com.brsx.torocus.model.CommOperateLog;

/**
 * 记录操作日志异步任务
 * @author Administrator
 *
 */
public class CommOperateLogTask implements Runnable {
	
	private Logger logger = LoggerFactory.getLogger(CommOperateLogTask.class);

	private JoinPoint joinpoint;
	private String sessionId;
	private JSONObject param;
	
	
	public CommOperateLogTask(JoinPoint joinpoint,String sessionId,JSONObject param) {
		super();
		this.joinpoint = joinpoint;
		this.sessionId = sessionId;
		this.param = param;
	}
	
	@Override
	public void run() {
		CommOperateLog operateLog = new CommOperateLog();
		
		operateLog.setCreated(new Date());
		String operator = null;
		
		boolean isShouldLog = true;
		
		//定位api信息
		String api = "";
		
		try {
			RequestMapping classRequestMapping = joinpoint.getTarget().getClass().getAnnotation(RequestMapping.class);
			api = getApiPath(classRequestMapping);
			
			MethodSignature signature = (MethodSignature) joinpoint.getSignature();
			
			Method method = joinpoint.getTarget().getClass().getMethod(signature.getName(), signature.getParameterTypes());
			if (method != null) {
				if (method.isAnnotationPresent(RequestMapping.class)) {
					api = api + "/" + getApiPath(method.getAnnotation(RequestMapping.class));
					
					RequestMapping mapping = method.getAnnotation(RequestMapping.class);
					RequestMethod[] methods = mapping.method();
					for (RequestMethod requestMethod : methods) {
						if (requestMethod == RequestMethod.GET) {
							isShouldLog = false;
							break;
						}
					}
				}
				if (method.isAnnotationPresent(PostMapping.class)) {
					api = api + "/" + getApiPath(method.getAnnotation(PostMapping.class));
				}
				if (method.isAnnotationPresent(GetMapping.class)) {
					api = api + "/" + getApiPath(method.getAnnotation(GetMapping.class));
					isShouldLog = false;
				}
			}
			if (!api.startsWith("/")) {
				api = "/" + api;
			}
			api.replaceAll("//", "/");
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(">>>>>>>>>{定位api信息错误}:", e);
		} 
		
		if (!isShouldLog) {
			return;
		}
		
		try {
			if (sessionId != null && !"".equals(sessionId)) {
				Map<String, Object> userInfo = PcSessionResource.getUserInfo(sessionId);
				if (userInfo == null) {
					userInfo = AppSessionResource.getUserInfo(sessionId);
				}
				if (userInfo != null) {
					operator = userInfo.get("userId").toString();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(">>>>>>>>>{定位操作人id}:", e);
		}
		
		//===========处理参数
		Object[] args = joinpoint.getArgs();
		JSONObject methodParamObj = new JSONObject(16);
		try {
			
			MethodSignature signature = (MethodSignature) joinpoint.getSignature();
			Method method = joinpoint.getTarget().getClass().getMethod(signature.getName(), signature.getParameterTypes());
			Parameter[] parameters = method.getParameters();
			for (int i = 0; i < parameters.length; i++) {
				
				if (args[i] instanceof HttpServletRequest 
					|| args[i] instanceof MultipartFile 
					|| args[i] instanceof HttpServletResponse) {
					continue;
				}
				methodParamObj.put(parameters[i].getName(), args[i]);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			logger.error(">>>>>>>>>{获取参数信息错误}:", e);
		}
		
		operateLog.setApi(api);
		operateLog.setIp(param.getString("client_ip_addr"));
		operateLog.setOperator(operator);
		operateLog.setOperatorFrom(param.getString("operatorFrom"));
		
		param.remove("client_ip_addr");
		param.remove("operatorFrom");
		
		JSONObject paramInfos = new JSONObject();
		paramInfos.put("requestObjAttr", param);
		paramInfos.put("methodParam", methodParamObj);
		
		operateLog.setParams(paramInfos.toJSONString());
		
		CommOperateLogMapper commOperateLogMapper = AppUtil.getBean(CommOperateLogMapper.class);
		if (operateLog.getOperator() == null || "".equals(operateLog.getOperator())) {
			operateLog.setOperator("-1");
		}
		if (operateLog.getParams() == null || "".equals(operateLog.getParams())) {
			operateLog.setParams("-1");
		}
		if (operateLog.getIp() == null || "".equals(operateLog.getIp())) {
			operateLog.setIp("-1");
		}
		
		try {
			commOperateLogMapper.create(operateLog);
		} catch (Exception e) {
			logger.error(">>>>>>>>>{insert日志数据错误}:", e);
		}
		
		param = null;
		paramInfos = null;
		methodParamObj = null;
		operateLog = null;
	}



	private String getApiPath(Object mappingAnto){
		if (mappingAnto == null) {
			return "";
		}
		String[] path = null;
		if (mappingAnto instanceof RequestMapping) {
			RequestMapping mapping = (RequestMapping) mappingAnto;
			if (mapping.path() != null && mapping.path().length > 0) {
				path = mapping.path();
			}else {
				path = mapping.value();
			}
		}
		
		if (mappingAnto instanceof PostMapping) {
			PostMapping mapping = (PostMapping) mappingAnto; 
			if (mapping.path() != null && mapping.path().length > 0) {
				path = mapping.path();
			}else {
				path = mapping.value();
			}
		}
		
		if (mappingAnto instanceof GetMapping) {
			GetMapping mapping = (GetMapping) mappingAnto; 
			if (mapping.path() != null && mapping.path().length > 0) {
				path = mapping.path();
			}else {
				path = mapping.value();
			}
		}
		if (path == null || path.length == 0) {
			return "";
		}
		
		return path[0];
	}
	

}
