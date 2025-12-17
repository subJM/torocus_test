package com.brsx.torocus.service;


import com.brsx.torocus.dto.UserGameDto;
import com.brsx.torocus.dto.UserGameLogDto;
import com.brsx.torocus.model.UserGameLog;

import java.util.List;
import java.util.Map;

public interface IUserGameLogService {

    UserGameLog getObjById(String gameLogId);

    Object modifyGameLogObjAndWalletById(UserGameLog modify);

    List<UserGameLogDto> getObjByUserId(Map<String, Object> map);

    List<UserGameLog> getWaitObjByUserId(Long userId);

    void finishGameLogObjAndWalletById(UserGameLog modify);

    List<UserGameLog> getExpireGameLog();

    List<UserGameLog> getByMap(Map<String, Object> map);

    /**
     * 查询内部和外部所有游戏记录
     */
    List<UserGameDto> getAll();

    /**
     * 通过用户查询id查询内部游戏记录
     */
    List<UserGameDto> getInByUidList(Map<String, Object> pMap);

    /**
     * 通过用户查询id查询外部游戏记录
     */
    List<UserGameDto> getOutByUidList(Map<String, Object> pMap);

    /**
     * 定时处理
     */
    void handleExpireGameLog(List<UserGameLog> userGameLogList);

    UserGameLog getObjByMsgId(Long msgId);

    void modify(UserGameLog modify);

    /**
     * 自动变更为失效
     */
    void autoChangeExpStatus();
}
