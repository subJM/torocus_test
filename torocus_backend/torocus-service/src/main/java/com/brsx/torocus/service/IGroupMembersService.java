package com.brsx.torocus.service;


import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.model.GroupMembers;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 群成员
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IGroupMembersService{

    /**
    * 根据ID获取单个数据
    */
    GroupMembers getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<GroupMembers> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(GroupMembers groupMembers);

    /**
    * 更新
    * @return
    */
    int update(GroupMembers groupMembers);


    /**
     * 查询群成员 管理员
     * @param groupId
     * @param uid
     * @param managerFlag
     * @param oneResult
     * @return
     */
    List<GroupMembersDto> getManagerMembersByGroupId(Long groupId, Long uid, Integer managerFlag, Boolean oneResult);

    /**
     * 查询群成员 管理员
     * @param groupId
     * @param uid
     * @param managerFlag
     * @param
     * @return
     */
    GroupMembersDto getManagerMembersByGroupId(Long groupId, Long uid, Integer managerFlag);

    /**
     * 删除成员数据
     * @param groupId
     * @param uid
     * @param
     * @return
     */
    int removeMember(Long groupId, Long uid);

    /**
     * 删除成员数据
     * @param groupId
     * @param
     * @param
     * @return
     */
    int removeMemberByGroupId(Long groupId);


    /**
     * 批量插入
     * @param groupMembers
     * @return
     */
    int createBatch(List<GroupMembers> groupMembers);

    /**
     * 退群
     */
    int deleteMemberByUidAndGid(Map<String, Object> pMap);
}

