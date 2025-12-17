package com.brsx.torocus.service;


import com.brsx.torocus.dto.ChatGroupLogDto;
import com.brsx.torocus.dto.ChatGroupUnpushLogDto;
import com.brsx.torocus.model.GroupUnpushMsg;
import com.brsx.torocus.vo.GroupChatUnPushMsgVO;
import com.brsx.torocus.vo.PrivateChatUnPushMsgVO;

import java.util.List;
import java.util.Map;

/**
 * 群消息未推送成功记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IGroupUnpushMsgService {

    /**
     * 根据ID获取单个数据
     */
    GroupUnpushMsg getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<GroupUnpushMsg> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(GroupUnpushMsg groupUnpushMsg);

    /**
     * 更新
     *
     * @return
     */
    int update(GroupUnpushMsg groupUnpushMsg);

    /**
     * 获取最后推送的消息
     */
    List<ChatGroupUnpushLogDto> getLastAndPushByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

    List<ChatGroupUnpushLogDto> getUnPushLogWithoutSelfByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

    List<ChatGroupLogDto> getChatLogByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

    int getMsgTotalByUser(Long gid);
}

