package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.dto.FriendApplyLogDto;
import com.brsx.torocus.dto.GroupApplyLogDto;
import com.brsx.torocus.mapper.GroupMembersMapper;
import com.brsx.torocus.mapper.UserMapper;
import com.brsx.torocus.model.GroupMembers;
import com.brsx.torocus.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;

import com.brsx.torocus.mapper.UserApplyLogMapper;
import com.brsx.torocus.model.UserApplyLog;
import com.brsx.torocus.service.IUserApplyLogService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

@Service("userApplyLogService")
public class UserApplyLogServiceImpl implements IUserApplyLogService {

    @Resource
    private UserApplyLogMapper userApplyLogMapper;

    @Resource
    private UserMapper userMapper;

    @Resource
    private GroupMembersMapper groupMembersMapper;


    /**
     * 根据ID获取单个数据
     */
    public UserApplyLog getById(String id) {
        return userApplyLogMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return userApplyLogMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<UserApplyLog> getByMap(Map<String, Object> map) {
        return userApplyLogMapper.selectByMap(map);
    }

    @Override
    public List<UserApplyLog> getFriendApplyForByMap(Map<String, Object> map) {
        return userApplyLogMapper.getFriendApplyForByMap(map);
    }

    /**
     * 查询好友申请记录
     */
    @Override
    public List<FriendApplyLogDto> getApplyLog(String userId) {
        return userApplyLogMapper.getApplyLog(userId);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(UserApplyLog userApplyLog) {
        return userApplyLogMapper.create(userApplyLog);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(UserApplyLog userApplyLog) {
        return userApplyLogMapper.update(userApplyLog);
    }

    /**
     *
     * @param groupId
     * @param type
     * @return
     */
    @Override
    public List<GroupApplyLogDto> getGroupApply(Long groupId, Integer type) {
        return userApplyLogMapper.selectGroupApply(groupId, type);
    }

    @Override
    public List<UserApplyLog> getGroupApply(Long groupId, Long uid, Integer status) {

        Map<String,Object> map = new HashMap<>();
        map.put("groupId", groupId);
        map.put("uid", uid);
        map.put("status", status);

        return userApplyLogMapper.selectByMap(map);
    }

    @Override
    @Transactional
    public int doGroupApply(Long logId, Long groupId, Long uid, Integer status) {

        int r = 0;
        Date now = new Date();
        UserApplyLog params = new UserApplyLog();
        params.setId(logId);
        params.setModifyed(now);
        params.setStatus(status);
        r = userApplyLogMapper.update(params);

        if(r > 0){
            if(status.intValue() == 1){
                User user = userMapper.selectById(uid.toString());
                GroupMembers member = new GroupMembers();
                member.setUid(uid);
                member.setGroupId(groupId);
                member.setCreated(now);
                member.setModifyed(now);
                member.setMute(0);
                member.setManagerFlag(0);
                if(null != user){
                    member.setQName(user.getNickName());
                }
                boolean isMember = GroupUtil.isGroupMember(groupId, uid, false);
                if(!isMember){
                    r = groupMembersMapper.create(member);
                    if(r == 0){
                        throw new RuntimeException("添加群成员失败");
                    }
                }else {
                    r = 1;
                }
            }
        }else {
            throw new RuntimeException("更新申请状态异常");
        }

        return r;
    }

    @Override
    public int getNeedHandleApplyNumByUserId(String userId) {
        Map<String, Object> pMap = new HashMap<String,Object>();
        pMap.put("uid", userId);
        pMap.put("status", CommonConstants.APPLY_FOR_STATUS_0);
        pMap.put("type", CommonConstants.APPLY_FOR_FRIEND);
        int friendApplyNum =userApplyLogMapper.selectNeedHandleApplyNumByUserId(pMap);
        return friendApplyNum;
    }
}