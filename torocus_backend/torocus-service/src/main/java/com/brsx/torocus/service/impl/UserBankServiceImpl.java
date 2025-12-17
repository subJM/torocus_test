package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.UserBankMapper;
import com.brsx.torocus.model.UserBank;
import com.brsx.torocus.service.IUserBankService;

@Service("userBankService")
public class UserBankServiceImpl implements IUserBankService {

    @Resource
    private UserBankMapper userBankMapper;



    /**
    * 根据ID获取单个数据
    */
    public UserBank getById(String id){
        return userBankMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return userBankMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<UserBank> getByMap(Map<String,Object> map){
        return userBankMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(UserBank userBank){
        return userBankMapper.create(userBank);
    }

    /**
    * 更新
    * @return
    */
    public int update(UserBank userBank){
        return userBankMapper.update(userBank);
    }
}