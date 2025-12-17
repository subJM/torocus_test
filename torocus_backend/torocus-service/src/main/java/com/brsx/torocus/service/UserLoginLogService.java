package com.brsx.torocus.service;

import com.brsx.torocus.dto.UserLoginLogDto;
import com.brsx.torocus.model.UserLoginLog;

import java.util.List;
import java.util.Map;

/**
 * @description: TODO 用户登录日志
 * @date: 2020/7/28 0028 10:53
 */
public interface UserLoginLogService {
    /**
     * 根据ID获取单个数据
     */
    UserLoginLog getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserLoginLog> getByMap(Map<String, Object> map);

    /**
     * 获取用户操作记录
     */
    List<UserLoginLogDto> getByPhone(List<Long> list);

    /**
     * 获取用户操作记录
     */
    List<UserLoginLogDto> getByPh();

    /**
     * 新增
     *
     * @return
     */
    int create(UserLoginLog userLoginLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserLoginLog userLoginLog);
}
