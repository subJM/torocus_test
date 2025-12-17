package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.SysUserRebateLogDto;
import com.brsx.torocus.model.SysUserRebateLog;

import java.util.List;
import java.util.Map;


/**
 * 代理分成流水
 *
 * @author A porter
 * @email A porter
 * @date 2020-10-23 14:41:47
 */
public interface SysUserRebateLogMapper {


    /**
     * 根据ID获取单个数据
     */
    SysUserRebateLog selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<SysUserRebateLog> selectByMap(Map<String, Object> map);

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
     * 获取内部游戏记录
     */
    List<SysUserRebateLogDto> selectInRebateLog(Map<String, Object> map);

    /**
     * 获取外部游戏记录
     */
    List<SysUserRebateLogDto> selectOutRebateLog(Map<String, Object> params);

    void updateStatusToSuccessByIdList(List<Long> rebateLogIdList);
}
