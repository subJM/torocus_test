package com.brsx.torocus.mapper;

import com.brsx.torocus.model.SysUserLoginLog;
import java.util.List;
import java.util.Map;


/**
 * 后台系统用户登录日志表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface SysUserLoginLogMapper {


    /**
    * 根据ID获取单个数据
    */
    SysUserLoginLog selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<SysUserLoginLog> selectByMap(Map<String,Object> map);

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
