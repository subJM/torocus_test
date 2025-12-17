package com.brsx.torocus.service;


import com.brsx.torocus.model.SysUserApply;

import java.util.List;
import java.util.Map;

/**
 * 代理添加申请表
 *
 * @author yl
 * @email 1576492213@qq.com
 * @date 2020-11-02 12:16:22
 * @desc
 */
public interface ISysUserApplyService {

    /**
     * 根据ID获取单个数据
     */
    SysUserApply getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<SysUserApply> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(SysUserApply sysUserApply);

    /**
     * 更新
     *
     * @return
     */
    int update(SysUserApply sysUserApply);

    /**
     * 修改代理状态
     */
    int updateUserStatus(String id, String userId, String status) throws Exception;
}

