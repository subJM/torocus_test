package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.enums.SysUserEnum;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.dto.SysUserDto;
import com.brsx.torocus.mapper.SysUserApplyMapper;
import com.brsx.torocus.mapper.SysUserMapper;
import com.brsx.torocus.mapper.UserMapper;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserApply;
import com.brsx.torocus.service.ISysUserService;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;

@Service("sysUserService")
public class SysUserServiceImpl implements ISysUserService {

    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private SysUserApplyMapper sysUserApplyMapper;
    @Resource
    private UserMapper userMapper;

    /**
     * 根据ID获取单个数据
     */
    public SysUser getById(String id) {
        return sysUserMapper.selectById(id);
    }

    @Override
    public Map<String, Object> getData() {
        return sysUserMapper.selectData();
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return sysUserMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<SysUser> getByMap(Map<String, Object> map) {
        return sysUserMapper.selectByMap(map);
    }

    @Override
    public List<SysUser> getSysUserByMap(Map<String, Object> map) {
        return sysUserMapper.selectSysUserByMap(map);
    }

    @Override
    public List<SysUserDto> getByAccountAndNickName(Map<String, Object> map) {
        //查询平台管理员和一级代理列表
        int pageNo = (int) map.get("pageNo");
        int pageSize = (int) map.get("pageSize");
        PageHelper.startPage(pageNo, pageSize);
        List<SysUserDto> sysUsers = sysUserMapper.selectByAccountAndNickName(map);
        return getList(sysUsers, map);
    }

    public List<SysUserDto> getList(List<SysUserDto> sysUsers, Map<String, Object> map) {
        int userGrams = 0;
        int daySelfUserGrams = 0;
        int two = 0;
        int dayAll = 0;
        List<String> userIds = new ArrayList<>();
        int twoGameAll = 0;
        int dayTwoGameAll = 0;
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal dayTwoTotalIncome = BigDecimal.ZERO;
        Integer type = (Integer) map.get("type");

        List<Long> sysUserIds = new ArrayList<Long>(sysUsers.size());

        //找出外层用户id集合
        for (SysUserDto sysUserDto : sysUsers) {
            sysUserIds.add(sysUserDto.getId());
        }

        List<Map<String, Object>> allSelfInfoList = new ArrayList<Map<String, Object>>();//统计自己代理自己分享的用户 和让日 分享的用户 总list
        List<Map<String, Object>> allUserIdsInfoList = new ArrayList<Map<String, Object>>();//统计所有所属 user表的 id信息
        List<Map<String, Object>> allSysUserTotalIncomeList = new ArrayList<Map<String, Object>>();//统计所有sysuser的收益和当日收益
        List<SysUser> allLowerSysUserList = new ArrayList<SysUser>();//统计所有下级sysUser集合
        if (!sysUserIds.isEmpty()) {
            allSelfInfoList = sysUserMapper.selectSelfByIdYH(sysUserIds);
            allUserIdsInfoList = sysUserMapper.selectSelfUserYH(sysUserIds);
            allSysUserTotalIncomeList = sysUserMapper.selectTotalIncomeYH(sysUserIds);
            allLowerSysUserList = sysUserMapper.selectByAgentIds(sysUserIds);
        }

        for (SysUserDto sysUserDto : sysUsers) {
            String id = sysUserDto.getId().toString();
            //Map<String, Object> pMap = sysUserMapper.selectSelfById(id);
            // int daySelf = sysUserMapper.selectDaySelfById(id);
            Long self = 0l;//查询自己分享的用户数
            BigDecimal daySelf = BigDecimal.ZERO;//查询今日自己分享新增用户数

            for (Map<String, Object> selfMapInfo : allSelfInfoList) {
                if (id.equals(selfMapInfo.get("agency_id").toString())) {
                    self = (Long) selfMapInfo.get("self");
                    daySelf = (BigDecimal) selfMapInfo.get("daySelf");
                }
            }

            //List<String> user = sysUserMapper.selectSelfUser(id);//自己下面用户id集合
            List<String> user = new ArrayList<String>();
            for (Map<String, Object> userIdsInfo : allUserIdsInfoList) {
                if (id.equals(userIdsInfo.get("agency_id").toString())) {
                    user.add(userIdsInfo.get("id").toString());
                }
            }
            if (!CollectionUtils.isEmpty(user)) {
                userGrams = sysUserMapper.selectSelfUserGrams(user);//查询自己下面用户游戏总数
                daySelfUserGrams = sysUserMapper.selectDaySelfUserGrams(user);//查询自己下面今日游戏总数
            }

            //Map<String, Object> map1 = sysUserMapper.selectTotalIncome(id);//自己的总收益
            // sysUserMapper.selectDayTotalIncome(id);
            BigDecimal income = BigDecimal.ZERO;//自己的总收益
            BigDecimal dayTotalIncome = BigDecimal.ZERO;//自己今日新增总收益

            for (Map<String, Object> sysUserTotalIncome : allSysUserTotalIncomeList) {
                if (id.equals(sysUserTotalIncome.get("rc_id").toString())) {
                    income = (BigDecimal) sysUserTotalIncome.get("income");
                    dayTotalIncome = (BigDecimal) sysUserTotalIncome.get("dayTotalIncome");
                }
            }

            if (type == 1) {
                sysUserDto.setTypeName("총판");
                //二级代理数量
                int twoAgentNumber = 0;
                sysUserDto.setTwoAgentNumber(twoAgentNumber);
                //用户总数(包括二级代理与自己的用户)
                List<String> ids = new ArrayList<String>();//二级代理id集合

                for (SysUser sysUser : allLowerSysUserList) {
                    if (id.equals(sysUser.getAgencyId().toString())) {
                        ids.add(sysUser.getId().toString());
                    }
                }

                twoAgentNumber = ids.size();
                sysUserDto.setTwoAgentNumber(twoAgentNumber);

                if (!CollectionUtils.isEmpty(ids)) {
                    List<Map<String, Object>> lowerUserList = sysUserMapper.selectUserByAgentIdsYH(ids);
                    two = lowerUserList.size();

                    for (Map<String, Object> lowerUser : lowerUserList) {
                        Date created = (Date) lowerUser.get("created");
                        if (DateUtils.getCurrentDate().equals(DateUtils.getFromToString(created, null))) {
                            dayAll++;
                        }

                        userIds.add(lowerUser.get("id").toString());
                    }

                    //two = sysUserMapper.selectAll(ids);//查询二级代理下所有用户数量
                    //dayAll = sysUserMapper.selectDayAll(ids);//查询二级代理下今日新增用户数量
                    //userIds = sysUserMapper.selectTwoUserId(ids);//二级代理下所有用户id

                    //totalIncome = sysUserMapper.selectTwoTotalIncome(ids);//总消耗
                    //dayTwoTotalIncome = sysUserMapper.selectDayTwoTotalIncome(ids);//今日消耗
                    Map<String, Object> twoTotalIncomeAndDayMap = sysUserMapper.selectTwoTotalIncomeAndDayYH(ids);
                    totalIncome = (BigDecimal) twoTotalIncomeAndDayMap.get("income");
                    dayTwoTotalIncome = (BigDecimal) twoTotalIncomeAndDayMap.get("dayTotalIncome");
                }
                sysUserDto.setUserNumber(two + self);
                //今日新增用户数量
                sysUserDto.setDayUserNumber(dayAll + daySelf.longValue());
                //总局数
                if (!CollectionUtils.isEmpty(userIds)) {
                    twoGameAll = sysUserMapper.selectTwoGameAll(userIds);//二级代理下所有用户游戏总局数
                    dayTwoGameAll = sysUserMapper.selectDayTwoGameAll(userIds);
                }
                sysUserDto.setTotalGames(twoGameAll + userGrams);
                //今日新增
                sysUserDto.setDayUserGames(dayTwoGameAll + daySelfUserGrams);
                //总收益
                sysUserDto.setTotalMoney(totalIncome.add(income).toString());
                //今日新增收益
                sysUserDto.setDayIncome(dayTwoTotalIncome.add(dayTotalIncome).toString());
            } else if (type == 2) {
                sysUserDto.setTypeName("매장");
                //推荐码
                sysUserDto.setInviteCode(sysUserDto.getInviteCode());
                //用户总数
                sysUserDto.setUserNumber(self);
                //今日新增数量
                sysUserDto.setDayUserNumber(daySelf.longValue());
                //总局数
                sysUserDto.setTotalGames(userGrams);
                //用户当日局数
                sysUserDto.setDayUserGames(daySelfUserGrams);
                //总收益
                sysUserDto.setTotalMoney(income.toString());
                //今日新增收益
                sysUserDto.setDayIncome(dayTotalIncome.toString());
            }
        }
        return sysUsers;
    }

    @Override
    public List<SysUserDto> getTwoAgentList(Long id) {
        List<SysUser> sysUserList = sysUserMapper.selectTwoAgentInfo(id);
        List<SysUserDto> list = new ArrayList<>();
        for (SysUser sys : sysUserList) {
            SysUserDto sysUserDto = new SysUserDto();
            String userId = sys.getId().toString();
            sysUserDto.setId(sys.getId());
            sysUserDto.setNickName(sys.getNickName());
            sysUserDto.setPhone(sys.getPhone());
            sysUserDto.setCreated(sys.getCreated());
            sysUserDto.setRebateRate(sys.getRebateRate());
            sysUserDto.setStatus(sys.getStatus());
            sysUserDto.setTypeName("매장");
            //推荐码
            sysUserDto.setInviteCode(sys.getInviteCode());
            //用户总数
            Map<String, Object> pMap = sysUserMapper.selectSelfById(userId);//查询自己分享的用户数
            sysUserDto.setUserNumber((Long) pMap.get("self"));
            //今日新增数量
            // int daySelf = sysUserMapper.selectDaySelfById(userId);//查询自己分享新增用户数
            sysUserDto.setDayUserNumber((Long) pMap.get("daySelf"));
            //总局数
            List<String> user = sysUserMapper.selectSelfUser(userId);//自己下面用户id集合
            int userGrams = 0;
            int daySelfUserGrams = 0;
            if (!CollectionUtils.isEmpty(user)) {
                userGrams = sysUserMapper.selectSelfUserGrams(user);//查询自己下面用户游戏总数
                daySelfUserGrams = sysUserMapper.selectDaySelfUserGrams(user);//查询自己下面今日游戏总数
            }
            sysUserDto.setTotalGames(userGrams);
            //用户当日局数
            sysUserDto.setDayUserGames(daySelfUserGrams);
            Map<String, Object> map = sysUserMapper.selectTotalIncome(userId);
            //总收益
            sysUserDto.setTotalMoney(map.get("income").toString());
            //今日新增收益
            sysUserDto.setDayIncome(map.get("dayTotalIncome").toString());
            list.add(sysUserDto);
        }
        return list;
    }

    @Override
    public List<SysUserDto> getUserInfo(Long id, String nickName, String type) {
        return userMapper.selectUserListById(id, nickName);
    }

    @Override
    public List<SysUserDto> getAllUserInfo(Map<String, Object> params) {
        return sysUserMapper.selectAllUserInfo(params);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(SysUser sysUser) {
        return sysUserMapper.create(sysUser);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(SysUser sysUser) {
        return sysUserMapper.update(sysUser);
    }

    @Override
    public int getByPhone(String phone) {
        return sysUserMapper.selectByPhone(phone);
    }

    @Override
    public Map<String, Object> getInfo(Long id) {
        Map<String, Object> map = sysUserMapper.selectInfo(id);
        String typeName = (String) map.get("typeName");
        if ("행정관".equals(typeName)) {
            id = -1L;
        }
        BigDecimal totalAmount = sysUserMapper.selectTotalAmount(id);
        map.put("totalAmount", new DecimalFormat(",##0.000000").format(totalAmount));
        //今日新增用户
        map.put("dayNum", sysUserMapper.selectDayAdd());
        Date now = new Date();
        //当月新增人数
        map.put("monthNum", sysUserMapper.selectMonthAddNum(DateUtils.getFormatMonthStartEndDate(now), DateUtils.getFormatMonthEndDate(now)));
        //本周新增人数
        map.put("weekNum", sysUserMapper.selectMonthAddNum(DateUtils.getBeginDayOfWeek(), DateUtils.getEndDayOfWeek()));
        //三个月内新增
        map.put("threeMonthNum", sysUserMapper.selectMonthAddNum(DateUtils.getThreeMonth(), now));
        //半年内新增
        map.put("halfYearsNum", sysUserMapper.selectMonthAddNum(DateUtils.getHalfYears(), now));
        //总人数
        map.put("allNum", sysUserMapper.selectMonthAddNum(null, null));
        return map;
    }

    @Override
    public SysUser getByInviteCode(String sb) {
        return sysUserMapper.selectByInviteCode(sb);
    }

    @Override
    public List<SysUserApply> getApplyByName(Map<String, Object> map) {
        return sysUserApplyMapper.selectApplyByName(map);
    }

    @Override
    @Transactional
    public int resubmit(String id) {
        SysUser sysUser = sysUserMapper.selectById(id);
        sysUser.setStatus(SysUserEnum.STATUS_WAIT.code());
        sysUser.setModifyed(new Date());
        int i = sysUserMapper.update(sysUser);
        if (i > 0) {
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("sysUserId", id);
            SysUserApply sysUserApply = sysUserApplyMapper.selectByMap(pMap).get(0);
            sysUserApply.setStatus(SysUserEnum.STATUS_WAIT.code());
            sysUserApply.setGmtModified(new Date());
            i = sysUserApplyMapper.update(sysUserApply);
        }
        return i;
    }
}