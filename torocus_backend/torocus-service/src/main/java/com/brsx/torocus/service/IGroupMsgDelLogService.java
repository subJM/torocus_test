package com.brsx.torocus.service;


import com.alibaba.fastjson.JSONObject;

import java.util.Map;
import java.util.List;
import com.brsx.torocus.model.GroupMsgDelLog;

/**
 * 群消息删除记录表
 *
 * @author A porter
 * @email A porter
 * @date 2020-09-15 11:07:55
 * @desc
 */
public interface IGroupMsgDelLogService{

    /**
    * 根据ID获取单个数据
    */
    GroupMsgDelLog getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<GroupMsgDelLog> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(GroupMsgDelLog groupMsgDelLog);

    /**
    * 更新
    * @return
    */
    int update(GroupMsgDelLog groupMsgDelLog);

    GroupMsgDelLog getByObject(GroupMsgDelLog groupMsgDelLog);
}

