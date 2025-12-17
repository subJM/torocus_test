package com.brsx.torocus.service;


import com.brsx.torocus.dto.UserWalletLogDto;
import com.brsx.torocus.model.UserWalletLog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 用户钱包表流水
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserWalletLogService {

    /**
     * 根据ID获取单个数据
     */
    UserWalletLog getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 根据ID删除用户的额流水记录
     */
    int deleteByMap(Map<String, Object> map);

    /**
     * 获取数据集合
     */
    List<UserWalletLog> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserWalletLog userWalletLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserWalletLog userWalletLog);

    BigDecimal getTotalProceedsByUserId(Long userId);

    BigDecimal getTotalRebateAmountByMap(Map<String, Object> map);

    /**
     * //TODO 获取资产划转记录列表
     *
     * @param map
     * @return java.util.List<com.brsx.torocus.dto.UserWalletLogDto>
     * @author yl
     * @date 2021/4/9 0009 14:19
     */
    List<UserWalletLogDto> getSwapWalletLog(Map<String, Object> map);
}

