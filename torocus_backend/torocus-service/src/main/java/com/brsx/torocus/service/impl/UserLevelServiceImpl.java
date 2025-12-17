package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.UserLevelMapper;
import com.brsx.torocus.model.UserLevel;
import com.brsx.torocus.service.IUserLevelService;

@Service("userLevelService")
public class UserLevelServiceImpl implements IUserLevelService {

    @Resource
    private UserLevelMapper userLevelMapper;



    /**
    * 根据ID获取单个数据
    */
    public UserLevel getById(String id){
        return userLevelMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return userLevelMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<UserLevel> getByMap(Map<String,Object> map){
        return userLevelMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(UserLevel userLevel){
        return userLevelMapper.create(userLevel);
    }

    /**
    * 更新
    * @return
    */
    public int update(UserLevel userLevel){
        return userLevelMapper.update(userLevel);
    }
}