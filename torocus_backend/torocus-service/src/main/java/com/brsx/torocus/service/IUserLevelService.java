package com.brsx.torocus.service;


import com.brsx.torocus.model.UserLevel;

import java.util.List;
import java.util.Map;

/**
 * 用户层级关系
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserLevelService{

    /**
    * 根据ID获取单个数据
    */
    UserLevel getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserLevel> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserLevel userLevel);

    /**
    * 更新
    * @return
    */
    int update(UserLevel userLevel);
}

