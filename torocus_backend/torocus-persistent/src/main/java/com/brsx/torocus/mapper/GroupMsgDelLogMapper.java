package com.brsx.torocus.mapper;

import com.brsx.torocus.model.GroupMsgDelLog;
import java.util.List;
import java.util.Map;


/**
 * 群消息删除记录表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-09-15 11:07:55
 */
public interface GroupMsgDelLogMapper {


    /**
    * 根据ID获取单个数据
    */
    GroupMsgDelLog selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<GroupMsgDelLog> selectByMap(Map<String,Object> map);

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

    GroupMsgDelLog selectByObject(GroupMsgDelLog groupMsgDelLog);
}
