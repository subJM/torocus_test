package com.brsx.torocus.service;


import com.brsx.torocus.dto.ExportUserDto;
import com.brsx.torocus.dto.UserWalletDto;
import com.brsx.torocus.model.User;

import java.util.List;
import java.util.Map;

/**
 * 用户表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserService {

    /**
     * 根据ID获取单个数据
     */
    User getById(String id);

    /**
     * 根据昵称获取用户信息
     */
    User getByNickName(String nickName);

    /**
     * 根据电话获取单个数据
     */
    User getByPhone(String phone);

    /**
     * 根据手机模糊搜索
     */
    List<User> getAllByPhone(String phone);

    /**
     * 根据邮箱获取单个数据
     */
    User getByEmail(String email);

    /**
     * 根据id和电话查询用户信息
     */
    User getByIdAndPhone(Long idAndPhone);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<User> getByMap(Map<String, Object> map);

    /**
     * 根据id、手机号、昵称查询用户列表
     */
    List<UserWalletDto> getByIdAndPhoneAndNickName(Map<String, Object> map);

    /**
     * 导出
     */
    List<ExportUserDto> exportUser(Map<String, Object> map);

    /**
     * 根据手机号或者邮箱查询用户
     */
    List<User> getByPhoneAndEmail(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(User user);

    /**
     * 新增用户并奖励
     *
     * @param user
     * @param rewardFlag
     * @return
     */
    int createAndReward(User user, boolean rewardFlag);

    /**
     * 更新
     *
     * @return
     */
    int update(User user);

    /**
     * 开放给外部个人信息
     *
     * @param id
     * @return
     */
    Object outInfo(Long id);

    /**
     * 通过邀请码
     *
     * @param sb
     * @return
     */
    User getByInviteCode(String sb);

    int updateInviteCode(Long userId, String inviteCode);

    List<User> getUsers();

    /**
     * 一键禁止、开启
     */
    int updateBitStatus(String bitStatus);
    
    int updateStatus(Integer status);
    
    
}

