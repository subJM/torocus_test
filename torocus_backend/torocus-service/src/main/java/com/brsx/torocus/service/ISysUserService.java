package com.brsx.torocus.service;


import com.brsx.torocus.dto.SysUserDto;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserApply;

import java.util.List;
import java.util.Map;

/**
 * 后台用户
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface ISysUserService {

    /**
     * 根据ID获取单个数据
     */
    SysUser getById(String id);

    /**
     * 获取顶部统计数据
     */
    Map<String, Object> getData();

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<SysUser> getByMap(Map<String, Object> map);

    /**
     * 获取数据集合
     */
    List<SysUser> getSysUserByMap(Map<String, Object> map);

    /**
     * 根据用户名获取列表
     */
    List<SysUserDto> getByAccountAndNickName(Map<String, Object> map);


    /**
     * 根据一级代理id获取下面所有二级代理列表
     */
    List<SysUserDto> getTwoAgentList(Long id);

    /**
     * 获取二级代理下用户信息
     */
    List<SysUserDto> getUserInfo(Long id, String nickName, String type);

    /**
     * 获取所有用户信息
     */
    List<SysUserDto> getAllUserInfo(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(SysUser sysUser);

    /**
     * 更新
     *
     * @return
     */
    int update(SysUser sysUser);

    /**
     * 根据号码查询账号是否存在
     */
    int getByPhone(String phone);

    /**
     * 首页获取用户信息
     */
    Map<String, Object> getInfo(Long id);

    /**
     * 根据邀请码查询
     */
    SysUser getByInviteCode(String sb);

    /**
     * 获取审核列表
     */
    List<SysUserApply> getApplyByName(Map<String, Object> map);

    /**
     * 重新提交
     */
    int resubmit(String id);
}

