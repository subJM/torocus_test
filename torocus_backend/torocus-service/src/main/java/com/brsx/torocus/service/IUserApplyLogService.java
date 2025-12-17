package com.brsx.torocus.service;


import com.brsx.torocus.dto.FriendApplyLogDto;
import com.brsx.torocus.dto.GroupApplyLogDto;
import com.brsx.torocus.model.UserApplyLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户申请记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserApplyLogService {

    /**
     * 根据ID获取单个数据
     */
    UserApplyLog getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserApplyLog> getByMap(Map<String, Object> map);

    /**
     * 获取朋友申请记录列表
     */
    List<UserApplyLog> getFriendApplyForByMap(Map<String, Object> map);

    /**
     * 查询好友申请记录
     */
    List<FriendApplyLogDto> getApplyLog(String userId);

    /**
     * 新增
     *
     * @return
     */
    int create(UserApplyLog userApplyLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserApplyLog userApplyLog);



    /**
     * 获取群申请记录列表
     */
    List<GroupApplyLogDto> getGroupApply(Long groupId, Integer type);

    /**
     * 获取群申请记录列表
     */
    List<UserApplyLog> getGroupApply(Long groupId, Long uid, Integer status);

    /**
     * 处理群申请
     *
     * @return
     */
    int doGroupApply(Long logId, Long groupId, Long uid, Integer status);

    /**
     * 待处理申请数量(好友)
     */
    int getNeedHandleApplyNumByUserId(String userId);
}

