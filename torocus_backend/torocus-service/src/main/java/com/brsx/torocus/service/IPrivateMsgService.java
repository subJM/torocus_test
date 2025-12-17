package com.brsx.torocus.service;


import com.brsx.torocus.dto.ChatPrivateLogDto;
import com.brsx.torocus.model.PrivateMsg;
import com.brsx.torocus.vo.PrivateChatUnPushMsgVO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 个人消息记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IPrivateMsgService {

    /**
     * 根据ID获取单个数据
     */
    PrivateMsg getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<PrivateMsg> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(PrivateMsg privateMsg);

    /**
     * 新增游戏消息
     *
     * @return
     */
    Map<String,Object> createGameMsg(PrivateMsg privateMsg);

    /**
     * 更新
     *
     * @return
     */
    int update(PrivateMsg privateMsg);

    /**
     * 获取最后推送消息列表
     */
    List<ChatPrivateLogDto> getLastAndPushByObject(PrivateChatUnPushMsgVO parameter);

    /**
     * 获取记录条数
     */
    int getMsgTotalByUser(PrivateChatUnPushMsgVO parameter);

    /**
     * 获取消息内容
     */
    List<PrivateMsg> getChatLogByObject(PrivateChatUnPushMsgVO parameter);

    Map<String, Object> saveMessageAndRedPackets(PrivateMsg privateMsg, BigDecimal redPacketsAmount);
}

