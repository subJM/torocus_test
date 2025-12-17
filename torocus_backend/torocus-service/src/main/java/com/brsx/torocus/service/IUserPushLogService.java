package com.brsx.torocus.service;


import com.brsx.torocus.model.UserPushLog;

import java.util.List;
import java.util.Map;

/**
 * 用户推送记录表
 *
 * @author tang
 * @email tang
 * @date 2020-05-20 11:42:26
 * @desc
 */
public interface IUserPushLogService {

    /**
     * 根据ID获取单个数据
     */
    UserPushLog getById(Long id);

    /**
     * 根据ID删除单个数据
     */
    int delete(Long id);

    /**
     * 获取数据集合
     */
    List<UserPushLog> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserPushLog cUserPushLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserPushLog cUserPushLog);

    List<UserPushLog> getByUidOrderByCreateTimeAsc(Long cid);

    int modifyBatch(List<Long> modifyList);
}

