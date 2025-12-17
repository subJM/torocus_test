package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.*;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.*;
import com.brsx.torocus.vo.GroupChatUnPushMsgVO;
import com.brsx.torocus.vo.PrivateChatUnPushMsgVO;
import io.swagger.annotations.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;

import static com.brsx.torocus.common.constant.CommonConstants.*;

/**
 * @ClassName: NewsController
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 16:38
 * @Description:
 */
@Api(tags = "首页消息")
@RestController
@RequestMapping("app/chat")
public class NewsIosController extends BaseController {
	@Autowired
	private IPrivateMsgService privateMsgService;
	@Autowired
	private IUserFriendService userFriendService;
	@Autowired
	private IGroupUnpushMsgService groupUnpushMsgService;
	@Autowired
	private IRedPacketsPrivateService redPacketsPrivateService;
	@Autowired
	private IRedPacketsGroupService redPacketsGroupService;
	@Autowired
	private IRedPacketsGroupDetailService redPacketsGroupDetailService;
	@Autowired
	private IGroupMsgService groupMsgService;
	@Autowired
	private IUserGameLogService userGameLogService;
	@Autowired
	private IPrivateMsgDelLogService privateMsgDelLogService;
	@Autowired
	private IGroupMsgDelLogService groupMsgDelLogService;

	/**
	 * @author: yl
	 * @Description: 拉取未推送的个人消息
	 * @Date: 2020/7/28 0028 17:25
	 */
	@ApiOperation(value = "拉取未推送的个人消息", notes = "拉取未推送的个人消息", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@GetMapping(value = "/private/unpush/pull/simple")
	public Object pullUnPushPrivate() {
		HashMap<String, Object> jMap = new HashMap<String, Object>();
		try {
			Long uid = this.getCurrentUserIdApp();
			PrivateChatUnPushMsgVO privateChatUnPushMsgVO = new PrivateChatUnPushMsgVO();
			privateChatUnPushMsgVO.setUid(uid);
			privateChatUnPushMsgVO.setIsPush(MESSAGE_PUSH_STATUS_FAIL);
			String[] noMsgType = new String[4];
			noMsgType[0] = CommonConstants.MESSAGE_TYPE_ADD_FRIEND;
			noMsgType[1] = CommonConstants.MESSAGE_TYPE_ADD_FRIEND_SUCCESS;
			noMsgType[2] = CommonConstants.MESSAGE_TYPE_NOT_FRIENDS;
			noMsgType[3] = CommonConstants.MESSAGE_TYPE_AT_BLACKLIST;
			privateChatUnPushMsgVO.setMsgType(noMsgType);
			List<ChatPrivateLogDto> chatPrivateLogDtos = privateMsgService.getLastAndPushByObject(privateChatUnPushMsgVO);
			for (ChatPrivateLogDto chatPrivateLogDto : chatPrivateLogDtos) {
				Long suid = chatPrivateLogDto.getUid();
				Map<String, Object> pMap = new HashMap<String, Object>();
				pMap.put("uid", uid);
				pMap.put("fid", suid);
				UserFriendDto userFriendDto = userFriendService.getByUidAndFid(pMap).get(0);
				chatPrivateLogDto.setBigType("PRIVATE");
				chatPrivateLogDto.setHeadUrl(userFriendDto.getHeadimgurl());
				chatPrivateLogDto.setFriendNickname(userFriendDto.getNickName());
				chatPrivateLogDto.setFriendNote(userFriendDto.getNote());
			}
			jMap.put("code", "200");
			jMap.put("msg", "成功");
			jMap.put("data", chatPrivateLogDtos);
		} catch (Exception e) {
			e.printStackTrace();
			jMap.put("code", "500");
			jMap.put("msg", "失败");
		}
		return jMap;
	}


	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@GetMapping(value = "/chat/private/unpush/pull/simple")
	public Object pullUnPushPrivate2() {
		HashMap<String, Object> jMap = new HashMap<String, Object>();
		try {
			Long uid = this.getCurrentUserIdApp();
			PrivateChatUnPushMsgVO privateChatUnPushMsgVO = new PrivateChatUnPushMsgVO();
			privateChatUnPushMsgVO.setUid(uid);
			privateChatUnPushMsgVO.setIsPush(MESSAGE_PUSH_STATUS_FAIL);
			String[] noMsgType = new String[4];
			noMsgType[0] = CommonConstants.MESSAGE_TYPE_ADD_FRIEND;
			noMsgType[1] = CommonConstants.MESSAGE_TYPE_ADD_FRIEND_SUCCESS;
			noMsgType[2] = CommonConstants.MESSAGE_TYPE_NOT_FRIENDS;
			noMsgType[3] = CommonConstants.MESSAGE_TYPE_AT_BLACKLIST;
			privateChatUnPushMsgVO.setMsgType(noMsgType);
			List<ChatPrivateLogDto> chatPrivateLogDtos = privateMsgService.getLastAndPushByObject(privateChatUnPushMsgVO);
			for (ChatPrivateLogDto chatPrivateLogDto : chatPrivateLogDtos) {
				Long suid = chatPrivateLogDto.getUid();
				Map<String, Object> pMap = new HashMap<String, Object>();
				pMap.put("uid", uid);
				pMap.put("fid", suid);
				UserFriendDto userFriendDto = userFriendService.getByUidAndFid(pMap).get(0);
				chatPrivateLogDto.setBigType("PRIVATE");
				chatPrivateLogDto.setHeadUrl(userFriendDto.getHeadimgurl());
				chatPrivateLogDto.setFriendNickname(userFriendDto.getNickName());
				chatPrivateLogDto.setFriendNote(userFriendDto.getNote());
			}
			jMap.put("code", "200");
			jMap.put("msg", "成功");
			jMap.put("data", chatPrivateLogDtos);
		} catch (Exception e) {
			e.printStackTrace();
			jMap.put("code", "500");
			jMap.put("msg", "失败");
		}
		return jMap;
	}


	/**
	 * @author: yl
	 * @Description: 个人消息详情
	 * @Date: 2020/7/28 0028 17:46
	 */
	@ApiOperation(value = "个人消息详情", notes = "个人消息详情", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@RequestMapping(value = "private/unpush/pull/detail", method = RequestMethod.POST)
	public Object pullUnPushPrivate(@ApiParam(name = "startIndex", value = "索引,0开始", required = true) @RequestParam int startIndex,
	                                @ApiParam(name = "pageSize", value = "页大小", required = true) @RequestParam int pageSize,
	                                @ApiParam(name = "suid", value = "好友的id", required = true) @RequestParam Long suid) {
		HashMap<String, Object> jMap = new HashMap<String, Object>();
		try {
			Long uid = this.getCurrentUserIdApp();
			PrivateChatUnPushMsgVO privateChatUnPushMsgVO = new PrivateChatUnPushMsgVO();
			privateChatUnPushMsgVO.setStartIndex(startIndex);
			privateChatUnPushMsgVO.setPageSize(pageSize);
			privateChatUnPushMsgVO.setSuid(suid);
			privateChatUnPushMsgVO.setUid(uid);
			/******************************************删除消息时间**********************************************************/
			PrivateMsgDelLog privateMsgDelLog = new PrivateMsgDelLog();
			privateMsgDelLog.setFirstPartyId(uid);
			privateMsgDelLog.setSecondPartyId(suid);
			PrivateMsgDelLog queryObject = privateMsgDelLogService.getByObject(privateMsgDelLog);
			if (queryObject != null) {
				privateChatUnPushMsgVO.setTimeNode(queryObject.getDelTimeNode());
			}
			/******************************************删除消息时间**********************************************************/
			String[] noMsgType = new String[2];
			noMsgType[0] = CommonConstants.MESSAGE_TYPE_ADD_FRIEND;
			noMsgType[1] = CommonConstants.MESSAGE_TYPE_ADD_FRIEND_SUCCESS;
			privateChatUnPushMsgVO.setMsgType(noMsgType);
			int msgTotal = privateMsgService.getMsgTotalByUser(privateChatUnPushMsgVO);
			List<PrivateMsg> chatPrivateLogs = privateMsgService.getChatLogByObject(privateChatUnPushMsgVO);
			Collections.reverse(chatPrivateLogs);
			List<ChatPrivateLogDto> chatPrivateLogDtos = new ArrayList<ChatPrivateLogDto>();
			if (!CollectionUtils.isEmpty(chatPrivateLogs)) {
				for (PrivateMsg privateMsg : chatPrivateLogs) {
					ChatPrivateLogDto chatPrivateLogDto = new ChatPrivateLogDto();
					BeanUtils.copyProperties(privateMsg, chatPrivateLogDto);
					String msgType = chatPrivateLogDto.getType();
					if (msgType != null && MESSAGE_TYPE_SEND_REDPACKETS.equals(msgType)) {
						RedPacketsPrivate redPackets = redPacketsPrivateService.getRedPacketsByChatLogId(privateMsg.getId());
						if (null != redPackets) {
							chatPrivateLogDto.setRedPacketsPrivate(redPackets);
						}
					}
					if (msgType != null && MESSAGE_TYPE_RECIVE_GAME.equals(msgType)) {
						UserGameLog userGameLog = userGameLogService.getObjByMsgId(privateMsg.getId());
						if (userGameLog != null) {
							chatPrivateLogDto.setGameLogId(userGameLog.getId());
							chatPrivateLogDto.setGameName(userGameLog.getGameName());
							chatPrivateLogDto.setGameStatus(userGameLog.getStatus());
							chatPrivateLogDto.setDepositAmount(userGameLog.getDepositAmount());
							
							Date expTime = userGameLog.getExpTime();
							long interval = 0;
							if (expTime != null) {
								interval = expTime.getTime() - System.currentTimeMillis();
							}
							chatPrivateLogDto.setInterval(interval);
						}
						
					}
					chatPrivateLogDtos.add(chatPrivateLogDto);
				}
			}
			String showRedPacket = (String) SysConfigCache.getVal(SysConfigEnum.SHOW_REDPACKET_PRIVATE.code());
			Map<String, Object> rMap = new HashMap<String, Object>();
			rMap.put("msgObj", chatPrivateLogDtos);
			rMap.put("msgTotal", msgTotal);
			rMap.put("showRedPacket", showRedPacket);
			jMap.put("msg", "成功");
			jMap.put("code", "200");
			jMap.put("data", rMap);

		} catch (Exception e) {
			e.printStackTrace();
			jMap.put("code", "500");
			jMap.put("msg", "失败");
		}
		return jMap;
	}

	/**
	 * @author: yl
	 * @Description: 拉取未推送的群消息
	 * @Date: 2020/7/28 0028 17:48
	 */
	@ApiOperation(value = "拉取未推送的群消息", notes = "拉取未推送的群消息", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@RequestMapping(value = "group/unpush/pull/simple", method = RequestMethod.GET)
	public Object pullUnPushGroup() {
		HashMap<String, Object> jMap = new HashMap<String, Object>();
		try {
			Long uid = this.getCurrentUserIdApp();
			GroupChatUnPushMsgVO groupChatUnPushMsgVO = new GroupChatUnPushMsgVO();
			groupChatUnPushMsgVO.setUid(uid);
			groupChatUnPushMsgVO.setIsPush(MESSAGE_PUSH_STATUS_FAIL);
			List<ChatGroupUnpushLogDto> chatGroupUnpushLogDtos = groupUnpushMsgService.getLastAndPushByObject(groupChatUnPushMsgVO);
			if (chatGroupUnpushLogDtos.size() > 0) {
				for (Iterator<ChatGroupUnpushLogDto> it = chatGroupUnpushLogDtos.iterator(); it.hasNext(); ) {
					ChatGroupUnpushLogDto chatGroupUnpushLogDto = it.next();
					Long gid = chatGroupUnpushLogDto.getGroupId();
					GroupDto groupDto = GroupUtil.getGroupInfoCache(gid);
					if (groupDto.getIsDel() == 0) {
						boolean inGroup = false;
						List<GroupMembersDto> members = groupDto.getMembers();
						for (GroupMembersDto groupMembersDto : members) {
							Long memberId = groupMembersDto.getUid();
							if (memberId.longValue() == uid.longValue()) {
								inGroup = true;
								break;
							}
						}
						if (inGroup) {
							chatGroupUnpushLogDto.setBigType("GROUP");
							chatGroupUnpushLogDto.setHeadUrl(groupDto.getImg());
							chatGroupUnpushLogDto.setGroupName(groupDto.getName());
						} else {
							it.remove();
						}
					} else {
						it.remove();
					}
					jMap.put("code", "200");
					jMap.put("msg", "成功");
					jMap.put("data", chatGroupUnpushLogDtos);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			jMap.put("code", "500");
			jMap.put("msg", "失败");
		}
		return jMap;
	}

	/**
	 * @author: yl
	 * @Description: 群消息详情
	 * @Date: 2020/7/28 0028 18:29
	 */
	@ApiOperation(value = "群消息详情", notes = "群消息详情", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@RequestMapping(value = "group/unPush/pull/detail", method = RequestMethod.POST)
	public Object pullUnPushGroup(@ApiParam(name = "startIndex", value = "索引,0开始", required = true) @RequestParam int startIndex,
	                              @ApiParam(name = "pageSize", value = "页大小", required = true) @RequestParam int pageSize,
	                              @ApiParam(name = "gid", value = "群id", required = true) @RequestParam Long gid) {
		Map<String, Object> jMap = new HashMap<String, Object>();
		try {
			Long userId = this.getCurrentUserIdApp();
			GroupDto groupDto = GroupUtil.getGroupInfoCache(gid);
			List<GroupMembersDto> members = groupDto.getMembers();
			if (!CollectionUtils.isEmpty(members)) {
				boolean isExists = false;
				for (GroupMembersDto groupMembersDto : members) {
					if (userId.longValue() == groupMembersDto.getUid().longValue()) {
						isExists = true;
					}
				}
				if (!isExists) {
					return MsgUtil.failure(ResponseCode.NO_GROUP_MEMBER);
				}
			}
			GroupChatUnPushMsgVO groupChatUnPushMsgVO = new GroupChatUnPushMsgVO();
			groupChatUnPushMsgVO.setStartIndex(startIndex);
			groupChatUnPushMsgVO.setPageSize(pageSize);
			groupChatUnPushMsgVO.setUid(userId);
			groupChatUnPushMsgVO.setGid(gid);
			/******************************************删除消息时间**********************************************************/
			GroupMsgDelLog groupMsgDelLog = new GroupMsgDelLog();
			groupMsgDelLog.setUserId(userId);
			groupMsgDelLog.setGroupId(gid);
			GroupMsgDelLog queryObject = groupMsgDelLogService.getByObject(groupMsgDelLog);
			if (queryObject != null) {
				groupChatUnPushMsgVO.setTimeNode(queryObject.getDelTimeNode());
			}
			/******************************************删除消息时间**********************************************************/
			List<ChatGroupLogDto> chatGroupLogDtos = groupMsgService.getChatLogByObject(groupChatUnPushMsgVO);
			Collections.reverse(chatGroupLogDtos);
			if (!CollectionUtils.isEmpty(chatGroupLogDtos)) {
				for (ChatGroupLogDto chatGroupLogDto : chatGroupLogDtos) {
					String msgType = chatGroupLogDto.getType();
					if (msgType != null && GROUP_MESSAGE_TYPE_SEND_REDPACKETS.equals(msgType)) {
						RedPacketsGroup redPackets = redPacketsGroupService.getRedPacketsByChatLogId(chatGroupLogDto.getId());
						if (null != redPackets) {
							chatGroupLogDto.setRedPacketsGroup(redPackets);
							List<Long> ruids = redPacketsGroupDetailService.getRuidsByRedPacketId(redPackets.getId());
							if (ruids.contains(groupChatUnPushMsgVO.getUid())) {
								chatGroupLogDto.setIsReceive(GROUP_REDPACKET_RECEIVE_STATUS_YES);
							} else {
								chatGroupLogDto.setIsReceive(GROUP_REDPACKET_RECEIVE_STATUS_NO);
							}
						}

					}
				}
			}
			int msgTotal = groupMsgService.getMsgTotalByUser(groupChatUnPushMsgVO.getGid());
			String showRedPacket = (String) SysConfigCache.getVal(SysConfigEnum.SHOW_REDPACKET_GROUP.code());
			Map<String, Object> rMap = new HashMap<String, Object>();
			rMap.put("msgObj", chatGroupLogDtos);
			rMap.put("msgTotal", msgTotal);
			rMap.put("showRedPacket", showRedPacket);
			jMap.put("code", "200");
			jMap.put("msg", "成功");
			jMap.put("data", rMap);
		} catch (Exception e) {
			e.printStackTrace();
			jMap.put("code", "500");
			jMap.put("msg", "失败");
		}
		return jMap;
	}


	/**
	 * @author: xiaosa
	 * @Description: 删除个人消息
	 * @Date: 2020/7/28 0028 17:25
	 */
	@ApiOperation(value = "删除个人消息", notes = "删除个人消息", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@PostMapping(value = "remove/private/msg")
	public Object removePrivateMsg(@RequestParam Long friendId) {
		try {
			Long userId = this.getCurrentUserIdApp();
			PrivateMsgDelLog privateMsgDelLog = new PrivateMsgDelLog();
			privateMsgDelLog.setFirstPartyId(userId);
			privateMsgDelLog.setSecondPartyId(friendId);
			PrivateMsgDelLog queryObject = privateMsgDelLogService.getByObject(privateMsgDelLog);
			privateMsgDelLog.setDelTimeNode(new Date());
			if(queryObject != null){
				privateMsgDelLog.setId(queryObject.getId());
				privateMsgDelLogService.update(privateMsgDelLog);
			}else {
				privateMsgDelLogService.create(privateMsgDelLog);
			}
			return MsgUtil.success();
		}catch (Exception ex){
			ex.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: xiaosa
	 * @Description: 删除群消息
	 * @Date: 2020/7/28 0028 17:25
	 */
	@ApiOperation(value = "删除群消息", notes = "删除群消息", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@PostMapping(value = "remove/group/msg")
	public Object removeGroupMsg(@RequestParam Long groupId) {
		try {
			Long userId = this.getCurrentUserIdApp();
			GroupMsgDelLog groupMsgDelLog = new GroupMsgDelLog();
			groupMsgDelLog.setUserId(userId);
			groupMsgDelLog.setGroupId(groupId);
			GroupMsgDelLog queryObject = groupMsgDelLogService.getByObject(groupMsgDelLog);
			groupMsgDelLog.setDelTimeNode(new Date());
			if(queryObject != null){
				groupMsgDelLog.setId(queryObject.getId());
				groupMsgDelLogService.update(groupMsgDelLog);
			}else {
				groupMsgDelLogService.create(groupMsgDelLog);
			}
			return MsgUtil.success();
		}catch (Exception ex){
			ex.printStackTrace();
		}
		return MsgUtil.failure();
	}

}
