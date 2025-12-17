package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserGameDepositCfg;
import java.util.List;
import java.util.Map;


/**
 * 游戏押金配置
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 */
public interface UserGameDepositCfgMapper {


    /**
    * 根据ID获取单个数据
    */
    UserGameDepositCfg selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserGameDepositCfg> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(UserGameDepositCfg userGameDepositCfg);

    /**
    * 更新
    * @return
    */
    int update(UserGameDepositCfg userGameDepositCfg);

}
