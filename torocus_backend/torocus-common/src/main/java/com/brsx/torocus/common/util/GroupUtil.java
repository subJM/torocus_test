package com.brsx.torocus.common.util;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.dto.GroupAttribute.GroupAttributeDto;
import com.brsx.torocus.dto.GroupAttribute.OddsList;
import com.brsx.torocus.dto.GroupAttribute.ThunderPacketsAmountLimit;
import com.brsx.torocus.dto.GroupDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.mapper.GroupMapper;
import com.brsx.torocus.mapper.GroupMembersMapper;
import com.brsx.torocus.model.Group;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 群工具类
 *
 * @author Administrator
 */
public class GroupUtil {

    private static final int CAPACITY = 128;

    private static final Map<String, GroupDto> groupMap = new ConcurrentHashMap<String, GroupDto>(CAPACITY);

    /**
     * 创建群初始化默认属性
     *
     * @return
     */
    public static String generalAttributes() {


        GroupAttributeDto dto  = new GroupAttributeDto();
        dto.setAllowRedPacketsRob(true);
        dto.setAllowSpeak(true);
        dto.setAllowThunder(true);
        dto.setJionAuth(true);
        dto.setMemberProtect(false);
        dto.setUsePwd(false);
        dto.setMaxMemberCount(1000);

        OddsList oddsList = new OddsList();
        oddsList.setDesc("雷红包设定");
        oddsList.setOdds(new BigDecimal("1.6"));
        oddsList.setThunNum(7);
        List<OddsList> oddsLists = new ArrayList<>();
        oddsLists.add(oddsList);
        dto.setOddsList(oddsLists);

        ThunderPacketsAmountLimit thunderPacketsAmountLimit = new ThunderPacketsAmountLimit();
        thunderPacketsAmountLimit.setMax(1000);
        thunderPacketsAmountLimit.setMin(0);
        dto.setThunderPacketsAmountLimit(thunderPacketsAmountLimit);

        ThunderPacketsAmountLimit commonPacketsAmountLimit = new ThunderPacketsAmountLimit();
        commonPacketsAmountLimit.setMax(1000);
        commonPacketsAmountLimit.setMin(0);
        dto.setCommonPacketsAmountLimit(commonPacketsAmountLimit);
        return JSONObject.toJSONString(dto);
    }


    /**
     * 从缓存获取群信息,没有群信息就从数据库获取,再放入缓存
     *
     * @param groupId
     * @return
     */
    public static GroupDto getGroupInfoCache(Long groupId) {

        GroupDto groupDto = groupMap.get(groupId.toString());

        if (groupDto == null) {
            groupDto = new GroupDto();

            GroupMapper groupMapper = AppUtil.getBean(GroupMapper.class);
            //群基本信息
            Group group = groupMapper.selectById(groupId);
            BeanUtils.copyProperties(group, groupDto);
            //成员信息
            GroupMembersMapper groupMembersMapper = AppUtil.getBean(GroupMembersMapper.class);
            List<GroupMembersDto> members = groupMembersMapper.selectMembersByGroupId(groupId);
            groupDto.setMembers(members);
            groupMap.put(groupId.toString(), groupDto);
        }

        return groupDto;
    }


    /**
     * 同步群的缓存信息
     *
     * @param groupId
     */
    public static void synchGroupInfoCache(Long groupId) {

        GroupDto groupDto = new GroupDto();
        GroupMapper groupDao = AppUtil.getBean(GroupMapper.class);
        Group group = groupDao.selectById(groupId);
        BeanUtils.copyProperties(group, groupDto);
        GroupMembersMapper groupMembersMapper = AppUtil.getBean(GroupMembersMapper.class);
        List<GroupMembersDto> members = groupMembersMapper.selectMembersByGroupId(groupId);
        groupDto.setMembers(members);
        groupMap.put(groupId.toString(), groupDto);
    }

    /**
     * 同步群的缓存信息
     *
     * @param groupId
     */
    public static void removeGroupInfoCache(Long groupId) {
        groupMap.remove(groupId.toString());

    }

    /**
     * 是否为群主
     *
     * @param groupId
     */
    public static boolean isGroupOnwer(Long groupId, Long uid) {

        if(null == groupId || null == uid){
            return false;
        }

        GroupDto groupDto = GroupUtil.getGroupInfoCache(groupId);
        if(null == groupDto){
            return false;
        }

        if(null == groupDto.getOwner()){
            return false;
        }

        if(groupDto.getOwner().longValue() == uid.longValue()){
            return true;
        }

        return false;
    }

    /**
     * 是否为群成员/群管理员
     * @param groupId 群ID
     * @param uid 用户ID
     * @param isManager 是否为管理员
     * @return
     */
    public static boolean isGroupMember(Long groupId, Long uid, boolean isManager) {

        if(null == groupId || null == uid){
            return false;
        }

        GroupDto dto = GroupUtil.getGroupInfoCache(groupId);

        if(null == dto){
            return false;
        }

        List<GroupMembersDto> members = dto.getMembers();

        if(CollectionUtils.isEmpty(members)){
            return false;
        }

        for(GroupMembersDto member:members){
            if(member.getUid().longValue() == uid.longValue()){
                if(isManager){
                    if(null != member.getManagerFlag() && member.getManagerFlag().intValue() == 1){
                        return true;
                    }else {
                        return false;
                    }
                }else {
                    return true;
                }


            }
        }

        return false;
    }
}
