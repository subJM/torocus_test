package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.GroupMsgDelLogMapper;
import com.brsx.torocus.model.GroupMsgDelLog;
import com.brsx.torocus.service.IGroupMsgDelLogService;

@Service("groupMsgDelLogService")
public class GroupMsgDelLogServiceImpl implements IGroupMsgDelLogService {

    @Resource
    private GroupMsgDelLogMapper groupMsgDelLogMapper;



    /**
    * 根据ID获取单个数据
    */
    public GroupMsgDelLog getById(String id){
        return groupMsgDelLogMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return groupMsgDelLogMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<GroupMsgDelLog> getByMap(Map<String,Object> map){
        return groupMsgDelLogMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(GroupMsgDelLog groupMsgDelLog){
        return groupMsgDelLogMapper.create(groupMsgDelLog);
    }

    /**
    * 更新
    * @return
    */
    public int update(GroupMsgDelLog groupMsgDelLog){
        return groupMsgDelLogMapper.update(groupMsgDelLog);
    }

    @Override
    public GroupMsgDelLog getByObject(GroupMsgDelLog groupMsgDelLog) {
        return groupMsgDelLogMapper.selectByObject(groupMsgDelLog);
    }
}