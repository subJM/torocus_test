package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.ChatGroupLogDto;
import com.brsx.torocus.dto.ChatGroupUnpushLogDto;
import com.brsx.torocus.vo.GroupChatUnPushMsgVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;

import com.brsx.torocus.mapper.GroupUnpushMsgMapper;
import com.brsx.torocus.model.GroupUnpushMsg;
import com.brsx.torocus.service.IGroupUnpushMsgService;

@Service("groupUnpushMsgService")
public class GroupUnpushMsgServiceImpl implements IGroupUnpushMsgService {

	@Resource
	private GroupUnpushMsgMapper groupUnpushMsgMapper;


	/**
	 * 根据ID获取单个数据
	 */
	public GroupUnpushMsg getById(String id) {
		return groupUnpushMsgMapper.selectById(id);
	}

	/**
	 * 根据ID删除单个数据
	 */
	public int delete(String id) {
		return groupUnpushMsgMapper.delete(id);
	}

	/**
	 * 获取数据集合
	 */
	public List<GroupUnpushMsg> getByMap(Map<String, Object> map) {
		return groupUnpushMsgMapper.selectByMap(map);
	}

	/**
	 * 新增
	 *
	 * @return
	 */
	public int create(GroupUnpushMsg groupUnpushMsg) {
		return groupUnpushMsgMapper.create(groupUnpushMsg);
	}

	/**
	 * 更新
	 *
	 * @return
	 */
	public int update(GroupUnpushMsg groupUnpushMsg) {
		return groupUnpushMsgMapper.update(groupUnpushMsg);
	}

	@Override
	public List<ChatGroupUnpushLogDto> getLastAndPushByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO) {
		List<ChatGroupUnpushLogDto> chatGroupUnpushLogDtos = groupUnpushMsgMapper.getLastAndPushByObject(groupChatUnPushMsgVO);
		if (chatGroupUnpushLogDtos.size() > 0) {
			groupUnpushMsgMapper.updatePushStateBatch(groupChatUnPushMsgVO);
		}
		return chatGroupUnpushLogDtos;
	}

	@Override
	public List<ChatGroupUnpushLogDto> getUnPushLogWithoutSelfByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO) {
		List<ChatGroupUnpushLogDto> chatGroupUnpushLogDtos = groupUnpushMsgMapper.selectUnPushLogWithoutSelfByObject(groupChatUnPushMsgVO);
		List<Long> logIds = new ArrayList<>();
		if (chatGroupUnpushLogDtos.size() > 0) {
			for (ChatGroupUnpushLogDto chatGroupUnpushLogDto : chatGroupUnpushLogDtos) {
				logIds.add(chatGroupUnpushLogDto.getId());
			}
			groupChatUnPushMsgVO.setLogIds(logIds);
			groupUnpushMsgMapper.updatePushStateBatch(groupChatUnPushMsgVO);
		}
		return chatGroupUnpushLogDtos;
	}

	@Override
	public List<ChatGroupLogDto> getChatLogByObject(GroupChatUnPushMsgVO groupChatUnPushMsgVO) {
		return groupUnpushMsgMapper.selectChatLogByObject(groupChatUnPushMsgVO);
	}

	@Override
	public int getMsgTotalByUser(Long gid) {
		return groupUnpushMsgMapper.selectMsgTotalByUser(gid);
	}
}