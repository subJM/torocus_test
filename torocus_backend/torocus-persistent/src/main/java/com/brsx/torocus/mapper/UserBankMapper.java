package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserBank;
import java.util.List;
import java.util.Map;


/**
 * 用户绑定银行卡表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserBankMapper {


    /**
    * 根据ID获取单个数据
    */
    UserBank selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserBank> selectByMap(Map<String,Object> map);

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
