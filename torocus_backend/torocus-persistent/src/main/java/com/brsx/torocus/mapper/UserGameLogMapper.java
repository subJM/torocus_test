package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.UserGameDto;
import com.brsx.torocus.model.UserGameLog;

import java.util.List;
import java.util.Map;


/**
 * 用户游戏记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-08-28 12:42:40
 */
public interface UserGameLogMapper {


    /**
     * 根据ID获取单个数据
     */
    UserGameLog selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserGameLog> selectByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserGameLog userGameLog);

    /**
     * 通过id游戏记录
     */
    List<UserGameDto> selectByUidList(Map<String, Object> pMap);

    /**
     * 更新
     *
     * @return
     */
    int update(UserGameLog userGameLog);

    List<UserGameLog> getByUid(Map<String, Object> map);

    List<UserGameLog> getWaitObjByUserId(Long userId);

    List<UserGameLog> selectExpireGameLog();

    UserGameLog selectObjByMsgId(Long msgId);

    /**
     * 内部游戏记录
     */
    List<UserGameDto> selectAll();
}
