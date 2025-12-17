package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserGameRdhead;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 用户游戏随机头像表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-27 12:02:04
 */
public interface UserGameRdheadMapper {


    /**
    * 根据ID获取单个数据
    */
    UserGameRdhead selectById(Long id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserGameRdhead> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserGameRdhead userGameRdhead);

    /**
    * 更新
    * @return
    */
    int update(UserGameRdhead userGameRdhead);
    
    HashMap<String, Long> selectMinMaxId();

}
