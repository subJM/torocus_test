package com.brsx.torocus.mapper;

import com.brsx.torocus.model.SysUserApply;

import java.util.List;
import java.util.Map;


/**
 * 代理添加申请表
 *
 * @author yl
 * @email 1576492213@qq.com
 * @date 2020-11-02 12:16:22
 */
public interface SysUserApplyMapper {


    /**
     * 根据ID获取单个数据
     */
    SysUserApply selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<SysUserApply> selectByMap(Map<String, Object> map);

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
     * 获取审核列表
     */
    List<SysUserApply> selectApplyByName(Map<String, Object> map);
}
