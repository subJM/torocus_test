package com.brsx.torocus.mapper;

import com.brsx.torocus.model.SysUserWithdrawLog;

import java.util.List;
import java.util.Map;


/**
 * 
 * 
 * @author A porter
 * @email A porter
 * @date 2021-01-12 16:40:07
 */
public interface SysUserWithdrawLogMapper {


    /**
    * 根据ID获取单个数据
    */
    SysUserWithdrawLog selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<SysUserWithdrawLog> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(SysUserWithdrawLog sysUserWithdrawLog);

    /**
    * 更新
    * @return
    */
    int update(SysUserWithdrawLog sysUserWithdrawLog);

}
