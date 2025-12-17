package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.ChatPrivateLogDto;
import com.brsx.torocus.model.PrivateMsg;
import com.brsx.torocus.vo.PrivateChatUnPushMsgVO;

import java.util.List;
import java.util.Map;


/**
 * 个人消息记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface PrivateMsgMapper {


    /**
     * 根据ID获取单个数据
     */
    PrivateMsg selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<PrivateMsg> selectByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(PrivateMsg privateMsg);

    /**
     * 更新
     *
     * @return
     */
    int update(PrivateMsg privateMsg);

    /**
     * 获取最后推送消息列表
     */
    List<ChatPrivateLogDto> selectLastAndPushByObject(PrivateChatUnPushMsgVO parameter);

    List<ChatPrivateLogDto> selectLastMessageByObject(PrivateChatUnPushMsgVO privateChatUnPushMsgVO);
    /**
     * 获取记录条数
     */
    int selectMsgTotalByUser(PrivateChatUnPushMsgVO parameter);
    /**
     * 获取消息内容
     */
    List<PrivateMsg> selectChatLogByObject(PrivateChatUnPushMsgVO parameter);

    List<PrivateMsg> selectChatLogWithoutSelfByObject(PrivateChatUnPushMsgVO parameter);

    int updatePushStateBatch(PrivateChatUnPushMsgVO parameter);
}
