package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.GroupMembersDto;
import org.springframework.stereotype.Service;

import java.util.Map;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;

import com.brsx.torocus.mapper.GroupMembersMapper;
import com.brsx.torocus.model.GroupMembers;
import com.brsx.torocus.service.IGroupMembersService;
import org.springframework.util.CollectionUtils;

@Service("groupMembersService")
public class GroupMembersServiceImpl implements IGroupMembersService {

    @Resource
    private GroupMembersMapper groupMembersMapper;


    /**
     * 根据ID获取单个数据
     */
    public GroupMembers getById(String id) {
        return groupMembersMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return groupMembersMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<GroupMembers> getByMap(Map<String, Object> map) {
        return groupMembersMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(GroupMembers groupMembers) {
        return groupMembersMapper.create(groupMembers);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(GroupMembers groupMembers) {
        return groupMembersMapper.update(groupMembers);
    }

    @Override
    public List<GroupMembersDto> getManagerMembersByGroupId(Long groupId, Long uid, Integer managerFlag, Boolean oneResult) {
        return groupMembersMapper.selectManagerMembersByGroupId(groupId,uid,managerFlag,oneResult);
    }

    @Override
    public GroupMembersDto getManagerMembersByGroupId(Long groupId, Long uid, Integer managerFlag) {

        List<GroupMembersDto> groupMembersDtos = groupMembersMapper.selectManagerMembersByGroupId(groupId,uid,managerFlag,false);

        if(CollectionUtils.isEmpty(groupMembersDtos)){
            return null;
        }

        return groupMembersDtos.get(0);
    }

    @Override
    public int removeMember(Long groupId, Long uid) {
        return groupMembersMapper.removeMember(groupId,uid);
    }

    @Override
    public int removeMemberByGroupId(Long groupId) {
        return groupMembersMapper.removeMember(groupId, null);
    }

    @Override
    public int createBatch(List<GroupMembers> groupMembers) {
        return groupMembersMapper.createBatch(groupMembers);
    }

    @Override
    public int deleteMemberByUidAndGid(Map<String, Object> pMap) {
        return groupMembersMapper.deleteMemberByUidAndGid(pMap);
    }
}