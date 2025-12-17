package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.PrivateMsgDelLogMapper;
import com.brsx.torocus.model.PrivateMsgDelLog;
import com.brsx.torocus.service.IPrivateMsgDelLogService;

@Service("privateMsgDelLogService")
public class PrivateMsgDelLogServiceImpl implements IPrivateMsgDelLogService {

    @Resource
    private PrivateMsgDelLogMapper privateMsgDelLogMapper;



    /**
    * 根据ID获取单个数据
    */
    public PrivateMsgDelLog getById(String id){
        return privateMsgDelLogMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return privateMsgDelLogMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<PrivateMsgDelLog> getByMap(Map<String,Object> map){
        return privateMsgDelLogMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(PrivateMsgDelLog privateMsgDelLog){
        return privateMsgDelLogMapper.create(privateMsgDelLog);
    }

    /**
    * 更新
    * @return
    */
    public int update(PrivateMsgDelLog privateMsgDelLog){
        return privateMsgDelLogMapper.update(privateMsgDelLog);
    }

    @Override
    public PrivateMsgDelLog getByObject(PrivateMsgDelLog privateMsgDelLog) {
        return privateMsgDelLogMapper.selectByObject(privateMsgDelLog);
    }
}