package com.brsx.torocus.service;


import com.brsx.torocus.dto.ChatGroupLogDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.model.GroupMsg;
import com.brsx.torocus.vo.GroupChatUnPushMsgVO;

import java.util.List;
import java.util.Map;

/**
 * 群消息记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IGroupMsgService{

    /**
    * 根据ID获取单个数据
    */
    GroupMsg getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<GroupMsg> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(GroupMsg groupMsg);

    /**
    * 更新
    * @return
    */
    int update(GroupMsg groupMsg);

    Long saveGroupMsgLog(GroupMsg groupMsg);

    Map<String, Object> saveMessageAndRedPackets(GroupMsg groupMsg, Map<String, Object> pMap, List<GroupMembersDto> members);

    List<ChatGroupLogDto> getChatLogByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

    int getMsgTotalByUser(Long gid);
}

