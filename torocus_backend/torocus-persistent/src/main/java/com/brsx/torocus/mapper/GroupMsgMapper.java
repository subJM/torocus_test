package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.ChatGroupLogDto;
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
 */
public interface GroupMsgMapper {


	/**
	 * 根据ID获取单个数据
	 */
	GroupMsg selectById(String id);

	/**
	 * 根据ID获取单个数据
	 */
	int delete(String id);

	/**
	 * 获取数据集合
	 */
	List<GroupMsg> selectByMap(Map<String, Object> map);

	/**
	 * 新增
	 *
	 * @return
	 */
	int create(GroupMsg groupMsg);

	/**
	 * 更新
	 *
	 * @return
	 */
	int update(GroupMsg groupMsg);

	List<ChatGroupLogDto> selectChatLogByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO);

	int selectMsgTotalByUser(Long gid);
}
