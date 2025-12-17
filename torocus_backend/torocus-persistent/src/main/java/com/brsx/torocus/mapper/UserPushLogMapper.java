package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserPushLog;

import java.util.List;
import java.util.Map;


/**
 * 用户推送记录表
 *
 * @author A porter
 * @email A porter
 * @date 2020-11-03 10:04:06
 */
public interface UserPushLogMapper {


    /**
     * 根据ID获取单个数据
     */
    UserPushLog selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserPushLog> selectByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserPushLog userPushLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserPushLog userPushLog);

    List<UserPushLog> selectByUidOrderByCreateTimeAsc(Long uid);

    int updateBatch(List<Long> modifyList);
}
