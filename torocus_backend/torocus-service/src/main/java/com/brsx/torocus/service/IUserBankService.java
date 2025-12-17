package com.brsx.torocus.service;


import com.brsx.torocus.model.UserBank;

import java.util.List;
import java.util.Map;

/**
 * 用户绑定银行卡表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserBankService{

    /**
    * 根据ID获取单个数据
    */
    UserBank getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserBank> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserBank userBank);

    /**
    * 更新
    * @return
    */
    int update(UserBank userBank);
}

