package com.brsx.torocus.service;

import com.brsx.torocus.model.UserGameLog;

import java.util.Map;

public interface IUserGameService {

	/**
	 * 随机游戏匹配
	 * @param map
	 * @return
	 */
	public Object randomGameMatch(Map<String, String> map);
	/**
	 * 随机游戏结果
	 * @param map
	 * @return
	 */
	public Object randomGameResult(Map<String, String> map);

	public Object fingerGuessing(UserGameLog userGameLog);
}
