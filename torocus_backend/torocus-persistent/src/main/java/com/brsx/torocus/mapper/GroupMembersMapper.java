package com.brsx.torocus.mapper;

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
 */
public interface GroupMembersMapper {


    /**
     * 根据ID获取单个数据
     */
    GroupMembers selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<GroupMembers> selectByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(GroupMembers groupMembers);

    /**
     * 更新
     *
     * @return
     */
    int update(GroupMembers groupMembers);

    List<GroupMembersDto> selectMembersByGroupId(Long groupId);

    /**
     * 查询群成员 管理员
     * @param groupId
     * @param uid
     * @param managerFlag
     * @param oneResult
     * @return
     */
    List<GroupMembersDto> selectManagerMembersByGroupId(@Param("groupId") Long groupId, @Param("uid") Long uid, @Param("managerFlag") Integer managerFlag, @Param("oneResult") Boolean oneResult);


    /**
     * 删除成员数据
     * @param groupId
     * @param uid
     * @param
     * @return
     */
    int removeMember(@Param("groupId") Long groupId, @Param("uid") Long uid);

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

    int saveGroupMemberBatch(List<GroupMembers> appGroupMembersList);
}
