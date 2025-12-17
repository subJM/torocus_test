package com.brsx.torocus.service;


import com.brsx.torocus.model.SysUserLoginLog;

import java.util.List;
import java.util.Map;

/**
 * 后台系统用户登录日志表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface ISysUserLoginLogService{

    /**
    * 根据ID获取单个数据
    */
    SysUserLoginLog getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<SysUserLoginLog> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(SysUserLoginLog sysUserLoginLog);

    /**
    * 更新
    * @return
    */
    int update(SysUserLoginLog sysUserLoginLog);
}

