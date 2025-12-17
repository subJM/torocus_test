package com.brsx.torocus.admin.config;

import java.util.Enumeration;

import javax.servlet.http.HttpServletRequest;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.util.IPAddUtil;
import com.brsx.torocus.task.CommOperateLogTask;

@Configuration
@EnableAspectJAutoProxy
@Aspect
public class AopConfig {
	
	private static final String expPost = "@annotation(org.springframework.web.bind.annotation.PostMapping)";
	private static final String expGet = "@annotation(org.springframework.web.bind.annotation.GetMapping)";
	private static final String expBase = "@annotation(org.springframework.web.bind.annotation.RequestMapping)";
	        

	@Pointcut(value = expGet + "||" + expPost + "||" + expBase) 
	private void allControllerPontCut(){}
	
	@Autowired
	private ThreadPoolTaskScheduler threadPoolTaskScheduler; 
	
	//前置通知
	@Before(value = "allControllerPontCut()")
	public void before(JoinPoint joinPoint){
		
		RequestAttributes ra = RequestContextHolder.getRequestAttributes();
        ServletRequestAttributes sra = (ServletRequestAttributes) ra;
        HttpServletRequest request = sra.getRequest();
        
        JSONObject param = new JSONObject(28);
        
        //获取全部参数
		Enumeration<String> pnames = request.getParameterNames();
		while (pnames.hasMoreElements()) {
			String pname = pnames.nextElement();
			String value = request.getParameter(pname);
			param.put(pname, value);
		}
        
        try {
        	String ipAddress = IPAddUtil.getIpAddress(request);
        	param.put("client_ip_addr", ipAddress);
        	param.put("operatorFrom", CommonConstants.OP_FROM_ADMIN);
		} catch (Exception e) {}
        
        String sessionId = request.getHeader(CommonConstants.GLOBAL_SESSION_ID);
        if (sessionId == null || "".equals(sessionId)) {
			sessionId = request.getParameter(CommonConstants.GLOBAL_SESSION_ID);
		}
        
		threadPoolTaskScheduler.execute(new CommOperateLogTask(joinPoint,
				sessionId,
				param)
				);
	}
}
