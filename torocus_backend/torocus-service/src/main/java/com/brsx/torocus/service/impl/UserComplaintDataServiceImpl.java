package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.UserComplaintDataMapper;
import com.brsx.torocus.model.UserComplaintData;
import com.brsx.torocus.service.IUserComplaintDataService;

@Service("userComplaintDataService")
public class UserComplaintDataServiceImpl implements IUserComplaintDataService {

    @Resource
    private UserComplaintDataMapper userComplaintDataMapper;



    /**
    * 根据ID获取单个数据
    */
    public UserComplaintData getById(String id){
        return userComplaintDataMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return userComplaintDataMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<UserComplaintData> getByMap(Map<String,Object> map){
        return userComplaintDataMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(UserComplaintData userComplaintData){
        return userComplaintDataMapper.create(userComplaintData);
    }

    /**
    * 更新
    * @return
    */
    public int update(UserComplaintData userComplaintData){
        return userComplaintDataMapper.update(userComplaintData);
    }
}