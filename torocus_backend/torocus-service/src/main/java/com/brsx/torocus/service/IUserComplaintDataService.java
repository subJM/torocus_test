package com.brsx.torocus.service;


import com.brsx.torocus.model.UserComplaintData;

import java.util.List;
import java.util.Map;

/**
 * 用户投诉附件表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserComplaintDataService{

    /**
    * 根据ID获取单个数据
    */
    UserComplaintData getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserComplaintData> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserComplaintData userComplaintData);

    /**
    * 更新
    * @return
    */
    int update(UserComplaintData userComplaintData);
}

