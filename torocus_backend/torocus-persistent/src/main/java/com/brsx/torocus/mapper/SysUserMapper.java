package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.SysUserDto;
import com.brsx.torocus.model.SysUser;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * 后台用户
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface SysUserMapper {


    /**
     * 根据ID获取单个数据
     */
    SysUser selectById(String id);

    /**
     * 获取顶部统计数据
     */
    Map<String, Object> selectData();

    /**
     * 查询用户列表
     */
    List<SysUserDto> selectUserById(Long id, String nickName);

    /**
     * 查询二级代理数量
     */
    //Integer selectCount(String id);

    /**
     * 查询二级代理id集合
     */
    //List<String> selectTwoId(String id);

    List<SysUser> selectByAgentIds(List<Long> sysUserIds);

    /**
     * 查询自己下面用户id列表
     */
    List<String> selectSelfUser(String id);

    List<Map<String, Object>> selectSelfUserYH(List<Long> sysUserIds);

    /**
     * 查询二级代理下用户集合
     */
    //List<String> selectTwoUserId(List<String> id);

    /**
     * 查询二级代理下所有的人数
     */
    //Integer selectAll(List<String> id);

    /**
     * 查询二级代理下今日新增人数
     */
    //Integer selectDayAll(List<String> id);

    List<Map<String, Object>> selectUserByAgentIdsYH(List<String> id);

    /**
     * 查询二级代理下所有用户游戏的总局数
     */
    Integer selectTwoGameAll(List<String> id);

    /**
     * 查询二级代理下所有用户游戏的今日总局数
     */
    Integer selectDayTwoGameAll(List<String> id);

    /**
     * 查询自己下面用户
     */
    Map<String, Object> selectSelfById(String id);

    /**
     * 查询自己下面用户
     */
    List<Map<String, Object>> selectSelfByIdYH(List<Long> sysUserIds);

    /**
     * 查询自己下面今日新增用户
     */
    Integer selectDaySelfById(String id);


    /**
     * 查询自己下面用户游戏总数
     */
    Integer selectSelfUserGrams(List<String> id);

    /**
     * 查询自己游戏总数
     */
    Integer selectUserGrams(Long id);

    /**
     * 总消耗
     */
    Integer selectSelfGrams(List<String> id);

    /**
     * 自己总消耗
     */
    Integer selectGrams(Long id);

    /**
     * 今日消耗
     */
    Integer selectDaySelfGrams(List<String> id);

    /**
     * 自己今日消耗
     */
    Integer selectDayGrams(Long id);

    /**
     * 查询自己下面用户今日游戏总数
     */
    Integer selectDaySelfUserGrams(List<String> id);

    /**
     * 查询自己今日游戏总数
     */
    Integer selectDayUserGrams(Long id);

    /**
     * 根据ID获取单个数据
     */
    Integer delete(String id);

    /**
     * 获取数据集合
     */
    List<SysUser> selectByMap(Map<String, Object> map);

    /**
     * 获取数据集合
     */
    List<SysUser> selectSysUserByMap(Map<String, Object> map);

    /**
     * 根据账号和用户名获取列表
     */
    List<SysUserDto> selectByAccountAndNickName(Map<String, Object> map);

    /**
     * 获取二级代理用户列表信息
     */
    List<SysUser> selectTwoAgentInfo(Long id);

    /**
     * 新增
     *
     * @return
     */
    Integer create(SysUser sysUser);

    /**
     * 获取所有用户信息
     */
    List<SysUserDto> selectAllUserInfo(Map<String, Object> map);

    /**
     * 更新
     *
     * @return
     */
    Integer update(SysUser sysUser);

    /**
     * 查询自己的总收益
     */
    Map<String, Object> selectTotalIncome(String id);

    List<Map<String, Object>> selectTotalIncomeYH(List<Long> sysUserIds);

    /**
     * 查询自己今日新增的总收益
     */
    BigDecimal selectDayTotalIncome(String id);

    /**
     * 查询二级代理的所有总收益
     */
    //BigDecimal selectTwoTotalIncome(List<String> id);

    /**
     * 查询二级代理今日新增的所有总收益
     */
    //BigDecimal selectDayTwoTotalIncome(List<String> id);

    Map<String, Object> selectTwoTotalIncomeAndDayYH(List<String> id);

    /**
     * 根据号码查询账号是否存在
     */
    int selectByPhone(String phone);

    /**
     * 首页获取用户信息
     */
    Map<String, Object> selectInfo(Long id);

    /**
     * 今日新增用户
     */
    int selectDayAdd();

    /**
     * 获取用户总金额
     */
    BigDecimal selectTotalAmount(Long id);

    /**
     * 根据邀请码查询
     */
    SysUser selectByInviteCode(String sb);

    /**
     * 获取某个时间段时间新增用户
     */
    int selectMonthAddNum(@Param("start") Date start, @Param("end") Date end);


}
