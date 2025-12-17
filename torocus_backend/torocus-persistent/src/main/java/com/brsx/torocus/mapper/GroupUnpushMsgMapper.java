package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.ChatGroupLogDto;
import com.brsx.torocus.dto.ChatGroupUnpushLogDto;
import com.brsx.torocus.model.GroupUnpushMsg;
import com.brsx.torocus.vo.GroupChatUnPushMsgVO;

import java.util.List;
import java.util.Map;


/**
 * 群消息未推送成功记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface GroupUnpushMsgMapper {


	/**
	 * 根据ID获取单个数据
	 */
	GroupUnpushMsg selectById(String id);

	/**
	 * 根据ID获取单个数据
	 */
	int delete(String id);

	/**
	 * 获取数据集合
	 */
	List<GroupUnpushMsg> selectByMap(Map<String, Object> map);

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

	List<ChatGroupUnpushLogDto> selectUnPushLogWithoutSelfByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

	List<ChatGroupLogDto> selectChatLogByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

	int updatePushStateBatch(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

	void insertBatch(List<GroupUnpushMsg> unpushMsgList);
	int selectMsgTotalByUser(Long gid);
}
