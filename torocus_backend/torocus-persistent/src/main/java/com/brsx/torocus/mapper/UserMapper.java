package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.ExportUserDto;
import com.brsx.torocus.dto.SysUserDto;
import com.brsx.torocus.dto.UserWalletDto;
import com.brsx.torocus.model.User;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * 用户表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserMapper {


    /**
     * 根据ID获取单个数据
     */
    User selectById(String id);

    /**
     * 根据昵称获取用户信息
     */
    User selectByNickName(String nickName);

    /**
     * 根据电话获取单个数据
     */
    User getByPhone(String phone);

    /**
     * 根据手机模糊搜索
     */
    List<User> selectAllByPhone(String phone);

    /**
     * 根据邮箱获取单个数据
     */
    User selectByEmail(String email);

    /**
     * 根据id和电话查询用户信息
     */
    User getByIdAndPhone(Long idAndPhone);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<User> selectByMap(Map<String, Object> map);

    /**
     * 根据id、手机号、昵称查询用户列表
     */
    List<UserWalletDto> selectByIdAndPhoneAndNickName(Map<String, Object> map);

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
     * 更新
     *
     * @return
     */
    int update(User user);

    /**
     * 根据手机号查询
     *
     * @param phones
     * @return
     */
    List<User> getByPhoneList(@Param("phones") Collection<String> phones);

    User selectByInviteCode(String sb);

    int updateInviteCode(Map<String, Object> params);

    List<User> getUsers();

    List<SysUserDto> selectUserListById(Long id, String nickName);

    /**
     * 一键禁止、开启
     */
    int updateBitStatus(String bitStatus);
    /**
     * 一键禁用，启用
     * @param status
     * @return
     */
    int updateStatus(Integer status);
}
