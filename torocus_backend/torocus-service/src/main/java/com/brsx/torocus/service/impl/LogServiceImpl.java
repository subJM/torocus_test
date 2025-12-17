package com.brsx.torocus.service.impl;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;

import com.brsx.torocus.mapper.OutCallServerLogMapper;
import com.brsx.torocus.mapper.OutGameMapper;
import com.brsx.torocus.mapper.OutTokenMapper;
import com.brsx.torocus.service.ILogService;
import com.brsx.torocus.task.StoreExtInvokLogTask;

/**
 * 描述:日志service实现
 * @author colonel_zhou
 * 2020 年 上午11:11:37
 * @name:LogServiceImpl
 */
@Service
public class LogServiceImpl implements ILogService {
	

	@Resource
	private OutCallServerLogMapper outCallServerLogMapper;
	@Resource
	private OutTokenMapper outTokenMapper;
	@Resource
	private OutGameMapper outGameMapper;
	
	@Resource
	private ThreadPoolTaskScheduler scheduler;

	/**
	 * 存储外部调用记录
	 * @param request
	 */
	public void storeExtInvokLog(HttpServletRequest request,String bodyStr) {
		scheduler.execute(new StoreExtInvokLogTask(request,
				outCallServerLogMapper,
				outTokenMapper,
				outGameMapper,
				bodyStr));
	}

}
