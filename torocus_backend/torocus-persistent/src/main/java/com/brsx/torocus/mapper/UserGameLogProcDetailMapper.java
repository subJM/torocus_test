package com.brsx.torocus.mapper;

import java.util.List;
import java.util.Map;

import com.brsx.torocus.model.UserGameLogProcDetail;


/**
 * 用户游戏记录的过程详情
 * 
 * @author A porter
 * @email A porter
 * @date 2020-08-28 12:42:41
 */
public interface UserGameLogProcDetailMapper {


    /**
    * 根据ID获取单个数据
    */
    UserGameLogProcDetail selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserGameLogProcDetail> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserGameLogProcDetail userGameLogProcDetail);

    /**
    * 更新
    * @return
    */
    int update(UserGameLogProcDetail userGameLogProcDetail);

}
