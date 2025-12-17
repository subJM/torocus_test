package com.brsx.torocus.service;


import com.alibaba.fastjson.JSONObject;

import java.util.Map;
import java.util.List;
import com.brsx.torocus.model.PrivateMsgDelLog;

/**
 * 个人消息删除记录表
 *
 * @author A porter
 * @email A porter
 * @date 2020-09-15 11:07:55
 * @desc
 */
public interface IPrivateMsgDelLogService{

    /**
    * 根据ID获取单个数据
    */
    PrivateMsgDelLog getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<PrivateMsgDelLog> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(PrivateMsgDelLog privateMsgDelLog);

    /**
    * 更新
    * @return
    */
    int update(PrivateMsgDelLog privateMsgDelLog);

    PrivateMsgDelLog getByObject(PrivateMsgDelLog privateMsgDelLog);

}

