package com.brsx.torocus.service;


import com.brsx.torocus.dto.SysUserRebateLogDto;
import com.brsx.torocus.model.OutGameOglBill;
import com.brsx.torocus.model.SysUserRebateLog;
import com.brsx.torocus.model.UserGameLog;

import java.util.List;
import java.util.Map;

/**
 * 代理分成流水
 *
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 * @desc
 */
public interface ISysUserRebateLogService {

    /**
     * 根据ID获取单个数据
     */
    SysUserRebateLog getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<SysUserRebateLog> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(SysUserRebateLog sysUserRebateLog);

    /**
     * 更新
     *
     * @return
     */
    int update(SysUserRebateLog sysUserRebateLog);

    /**
     * 游戏账单分利(内部)
     *
     * @param gameLog
     * @return
     */
    Object rebInGameBill(UserGameLog gameLog);

    /**
     * 获取内部和外部游戏列表
     */
    List<SysUserRebateLogDto> getRebInGameBill(Map<String, Object> map);
    /**
     * 获取内部和外部游戏列表
     */
    List<SysUserRebateLogDto> getRebOutGameBill(Map<String, Object> map);

    /**
     * 游戏账单分利(外部)
     *
     * @param bill
     * @return
     */
    Object rebOutGameBill(OutGameOglBill bill);
}

