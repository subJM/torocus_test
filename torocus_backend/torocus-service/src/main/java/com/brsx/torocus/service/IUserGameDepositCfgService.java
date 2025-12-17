package com.brsx.torocus.service;

import com.brsx.torocus.model.UserGameDepositCfg;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: IUserGameDepositCfgService
 * @Author: yl
 * @CreateTime: 2021/4/27 0027 11:07
 * @Description: //TODO
 * @Version: 1.0
 */
public interface IUserGameDepositCfgService {
    /**
     * 根据id获取配置
     */
    UserGameDepositCfg getById(Long id);

    /**
     * 获取数据集合
     */
    List<UserGameDepositCfg> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserGameDepositCfg userGameDepositCfg);

    /**
     * 更新
     *
     * @return
     */
    int update(UserGameDepositCfg userGameDepositCfg);

    /**
     * 根据ID删除单个数据
     */
    int delete(Long id);
}
