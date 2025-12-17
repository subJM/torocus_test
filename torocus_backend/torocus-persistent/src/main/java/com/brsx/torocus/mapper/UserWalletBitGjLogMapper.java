package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserWalletBitGjLog;
import java.util.List;
import java.util.Map;


/**
 * 比特币归集日志
 * 
 * @author A porter
 * @email A porter
 * @date 2020-09-09 09:40:57
 */
public interface UserWalletBitGjLogMapper {


    /**
    * 根据ID获取单个数据
    */
    UserWalletBitGjLog selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserWalletBitGjLog> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserWalletBitGjLog userWalletBitGjLog);

    /**
    * 更新
    * @return
    */
    int update(UserWalletBitGjLog userWalletBitGjLog);

}
