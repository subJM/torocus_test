package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.dto.GroupDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.mapper.GroupMembersMapper;
import com.brsx.torocus.model.GroupMembers;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.GroupMapper;
import com.brsx.torocus.model.Group;
import com.brsx.torocus.service.IGroupService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

@Service("groupService")
public class GroupServiceImpl implements IGroupService {

    @Resource
    private GroupMapper groupMapper;

    @Resource
    private GroupMembersMapper groupMembersMapper;



    /**
    * 根据ID获取单个数据
    */
    public Group getById(Long id){
        return groupMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    @Transactional
    public int delete(Long id){
        int r = groupMapper.delete(id);
        if(r > 0){
            r = groupMembersMapper.removeMember(id, null);
        }
        return r;
    }

    /**
    * 获取数据集合
    */
    public List<Group> getByMap(Map<String,Object> map){
        return groupMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(Group group){
        return groupMapper.create(group);
    }

    /**
    * 更新
    * @return
    */
    public int update(Group group){
        return groupMapper.update(group);
    }

    @Override
    @Transactional
    public int transfer(Long groupId, Long uid) {

        Group params = new Group();
        params.setId(groupId);
        params.setOwner(uid);
        int r = groupMapper.update(params);
        if(r > 0){
            GroupDto oldGroup = GroupUtil.getGroupInfoCache(groupId);
            List<GroupMembersDto> members = groupMembersMapper.selectManagerMembersByGroupId(groupId, uid ,null, true);
            if(CollectionUtils.isEmpty(members)){
                throw new RuntimeException("未找到数据");
            }

            GroupMembersDto member = members.get(0);
            GroupMembers memParams = new GroupMembersDto();
            memParams.setId(member.getId());
            memParams.setManagerFlag(1);
            r = groupMembersMapper.update(memParams);
            if(r == 0){
                throw new RuntimeException("修改新群主为管理员失败");
            }
            //经过产品确认 转让群后 群主变为普通群成员
            Long oldOwner = oldGroup.getOwner();
            if(null != oldOwner){
                List<GroupMembersDto> oldOnwerInfo = groupMembersMapper.selectManagerMembersByGroupId(groupId, oldOwner ,1, true);
                if(CollectionUtils.isEmpty(oldOnwerInfo)){
                    throw new RuntimeException("未找到就群主数据");
                }
                GroupMembers oldOwnerParams = new GroupMembersDto();
                oldOwnerParams.setId(oldOnwerInfo.get(0).getId());
                oldOwnerParams.setManagerFlag(0);
                r = groupMembersMapper.update(oldOwnerParams);
            }
        }
        return r;
    }

    @Override
    @Transactional
    public int saveGroup(Group group, List<Long> memberIds) {
        groupMapper.create(group);
        Long groupId = group.getId();
        List<GroupMembers> appGroupMembersList = new ArrayList<GroupMembers>();
        for (Long memberId : memberIds) {
            GroupMembers appGroupMembers = new GroupMembers();
            if(memberId.equals(group.getOwner())) {
                appGroupMembers.setManagerFlag(1);
            }else {
                appGroupMembers.setManagerFlag(0);
            }
            appGroupMembers.setGroupId(groupId);
            appGroupMembers.setUid(memberId);
            appGroupMembers.setCreated(new Date());
            appGroupMembersList.add(appGroupMembers);
        }
        int isOk = groupMembersMapper.saveGroupMemberBatch(appGroupMembersList);
        return isOk;
    }
}