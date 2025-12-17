package com.brsx.torocus.service;

import javax.servlet.http.HttpServletRequest;

/**
 * 描述:日志service
 * @author colonel_zhou
 * 2020 年 上午11:11:09
 * @name:LogService
 */
public interface ILogService {

	/**
	 * 存储外部调用记录
	 * @param request
	 */
	public void storeExtInvokLog(HttpServletRequest request,String bodyStr);
}
