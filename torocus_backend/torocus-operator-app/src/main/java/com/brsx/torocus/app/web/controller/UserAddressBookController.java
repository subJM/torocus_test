package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.resource.WebSocketResource;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.common.util.ImChatMsgUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.FriendApplyLogDto;
import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.dto.UserGroupDto;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.*;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;


/**
 * 用户通讯录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-27 18:00:04
 */
@Api(value = "用户通讯录", tags = "用户通讯录")
@Controller
@RequestMapping("userAddressBook")
public class UserAddressBookController extends BaseController {

	@Autowired
	private IUserGroupAddressBookService userGroupAddressBookService;
	@Autowired
	private IUserFriendService userFriendService;
	@Autowired
	private IUserApplyLogService userApplyLogService;
	@Autowired
	private IUserService userService;
	@Autowired
	private IPrivateMsgService privateMsgService;
	@Autowired
	private IGroupMembersService groupMembersService;

	/**
	 * @author: yl
	 * @Description: 通讯录好友列表查询
	 * @Date: 2020/7/27 0031 18:20:04
	 */
	@ApiOperation(value = "通讯录好友列表", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = UserFriendDto.class)
	})
	@ResponseBody
	@GetMapping("friendPage")
	public Object friendPage() {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			List<UserFriendDto> userFriendDtos = userFriendService.getMoreById(userId.toString());
			return MsgUtil.success(userFriendDtos);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description: 群聊列表查询
	 * @Date: 2020/7/27 0031 10:55
	 */
	@ApiOperation(value = "群聊列表", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = UserGroupAddressBook.class)
	})
	@ResponseBody
	@GetMapping("groupPage")
	public Object page() {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			List<UserGroupDto> userGroupDtos = userGroupAddressBookService.getGroupById(userId.toString());
			return MsgUtil.success(userGroupDtos);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @Description: 获取好友申请列表
	 * @Date: 2020/7/27 0027 15:13
	 * @author yl
	 */
	@ApiOperation(value = "获取新的朋友列表", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = FriendApplyLogDto.class)
	})
	@ResponseBody
	@GetMapping("applyLog")
	public Object applyLog() {
		try {
			Long userId = this.getCurrentUserIdApp();
			List<FriendApplyLogDto> applyLogDtos = userApplyLogService.getApplyLog(userId.toString());
			return MsgUtil.success(applyLogDtos);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description:
	 * @Date: 2020/7/30 0031 11:02
	 */
	@ApiOperation(value = "添加好友", notes = "添加好友", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@PostMapping(value = "addFriend")
	public Object addFriend(@ApiParam(name = "searchId", value = "搜索的id", required = true) @RequestParam String searchId,
	                        @ApiParam(name = "note", value = "备注", required = false) @RequestParam(required = false) String note,
	                        @ApiParam(name = "applyRemark", value = "申请说明", required = false) @RequestParam(required = false) String applyRemark) {
		int isOk;
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			Map<String, Object> pMap = new HashMap<String, Object>();
			pMap.put("userId", userId);
			pMap.put("fid", searchId);
			List<UserApplyLog> userApplyLogs = userApplyLogService.getFriendApplyForByMap(pMap);
			if (userApplyLogs != null && userApplyLogs.size() > 0) {
				UserApplyLog userApplyLog = userApplyLogs.get(0);
				userApplyLog.setNote(note);
				userApplyLog.setRemark(applyRemark);
				userApplyLog.setModifyed(new Date());
				isOk = userApplyLogService.update(userApplyLog);
			} else {
				UserApplyLog applyLog = new UserApplyLog();
				applyLog.setUid(userId);
				applyLog.setFid(Long.valueOf(searchId));
				applyLog.setType(CommonConstants.APPLY_FOR_FRIEND);
				applyLog.setStatus(CommonConstants.APPLY_FOR_STATUS_0);
				applyLog.setNote(note);
				applyLog.setRemark(applyRemark);
				applyLog.setCreated(new Date());
				isOk = userApplyLogService.create(applyLog);
			}
			if (isOk > 0) {
				WebSocketSession rpSession = WebSocketResource.getSessionApp(searchId);
				//推送到APP
				if (rpSession != null) {
					Map<String, Object> pushMap = new HashMap<String, Object>();
					pushMap.put("msgType", CommonConstants.MESSAGE_TYPE_ADD_FRIEND);
					WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.privateMessage(pushMap));
				}
				return MsgUtil.success();
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description: 待处理申请数量(好友)
	 * @Date: 2020/7/30 0030 11:14
	 */
	@ApiOperation(value = "待处理申请数量(好友)", notes = "待处理申请数量(好友)", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@GetMapping(value = "applynum")
	public Object applyNum() {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			int applyNum = userApplyLogService.getNeedHandleApplyNumByUserId(userId.toString());
			return MsgUtil.success(applyNum);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	/**
	 * @author: yl
	 * @Description: 处理好友申请
	 * @Date: 2020/7/30 0030 11:32
	 */
	@ApiOperation(value = "处理好友申请", notes = "处理好友申请", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@RequestMapping(value = "handle/addApply", method = RequestMethod.POST)
	public Object handleFriendApply(@ApiParam(name = "fid", value = "好友id", required = true) @RequestParam Long fid,
	                                @ApiParam(name = "state", value = "同意/拒绝标识,1同意2拒绝", required = true) @RequestParam Integer state) {
		int isOk = -1;
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			Map<String, Object> pMap = new HashMap<String, Object>();
			pMap.put("userId", fid);
			pMap.put("fid", userId);
			List<UserApplyLog> applyLogs = userApplyLogService.getFriendApplyForByMap(pMap);
			if (applyLogs != null && applyLogs.size() > 0) {
				UserApplyLog applyLog = applyLogs.get(0);
				if (state == 1) {
					List<UserFriend> friendList = new ArrayList<UserFriend>();
					UserFriend userFriend1 = new UserFriend();
					Date now = new Date();
					userFriend1.setCreated(now);
					userFriend1.setUid(userId);
					userFriend1.setFid(fid);
					UserFriend userFriend2 = new UserFriend();
					userFriend2.setCreated(now);
					userFriend2.setUid(fid);
					userFriend2.setFid(userId);
					userFriend2.setNote(applyLog.getNote());
					friendList.add(userFriend1);
					friendList.add(userFriend2);
					userFriendService.saveFriendRelationList(friendList);
					//推送
					PrivateMsg privateMsg = new PrivateMsg();
					privateMsg.setUid(userId);
					privateMsg.setRuid(fid);
					privateMsg.setCreated(now);
					privateMsg.setType(CommonConstants.MESSAGE_TYPE_ADD_FRIEND_SUCCESS);
					privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
					privateMsgService.create(privateMsg);
					Long logId = privateMsg.getId();
					WebSocketSession rpSession = WebSocketResource.getSessionApp(fid.toString());
					//推送到APP
					if (logId != null && rpSession != null) {
						Map<String, Object> pushMap = new HashMap<String, Object>();
						pushMap.put("msgType", CommonConstants.MESSAGE_TYPE_ADD_FRIEND_SUCCESS);
						pushMap.put("fid", fid);
						pushMap.put("uid", userId);
						pushMap.put("logId", logId);
						WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.privateMessage(pushMap));
						//更新推送状态
						PrivateMsg pushLog = new PrivateMsg();
						pushLog.setId(logId);
						pushLog.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
						pushLog.setModifyed(now);
						privateMsgService.update(pushLog);
					}
				}
				applyLog.setStatus(state);
				applyLog.setModifyed(new Date());
				isOk = userApplyLogService.update(applyLog);
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		if (isOk > 0) {
			return MsgUtil.success();
		} else {
			return MsgUtil.failure();
		}
	}

	/**
	 * @author: yl
	 * @Description: 删除好友
	 * @Date: 2020/7/30 0030 11:32
	 */
	@ApiOperation(value = "删除好友", notes = "删除好友", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@RequestMapping(value = "remove/friend", method = RequestMethod.POST)
	public Object deleteFriend(@ApiParam(name = "fid", value = "好友id", required = true) @RequestParam Long fid) {
		try {
			Long userId = this.getCurrentUserIdApp();
			Map<String, Object> pMap = new HashMap<String, Object>();
			pMap.put("uid", userId);
			pMap.put("fid", fid);
			int isOk = userFriendService.deleteFriendDoubleByMap(pMap);
			if (isOk > 0) {
				return MsgUtil.success();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @Description: 好友详情
	 * @Date: 2020/7/27  15:13
	 * @author yl
	 */
	@ApiOperation(value = "好友详情", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@GetMapping("detail")
	public Object view(@ApiParam(name = "fid", value = "好友id") @RequestParam Long fid) {

		try {
			Long userId = this.getCurrentUserIdApp();
			User user = userService.getById(fid.toString());
			Map<String, Object> rMap = new HashMap<String, Object>();
			rMap.put("id", user.getId());
			rMap.put("phone", user.getPhone());
			rMap.put("nickName", user.getNickName());
			rMap.put("fid", fid);
			rMap.put("headImgUrl", user.getHeadimgurl());
			rMap.put("sex", user.getSex());
			rMap.put("name", user.getRealName());
			rMap.put("signature", user.getSignature());
			Map<String, Object> pMap = new HashMap<String, Object>();
			pMap.put("uid", userId);
			pMap.put("fid", fid);
			List<UserFriendDto> userFriendDtos = userFriendService.getByUidAndFid(pMap);
			if (userFriendDtos != null && userFriendDtos.size() > 0) {
				UserFriendDto userFriend = userFriendDtos.get(0);
				rMap.put("note", userFriend.getNote());
				rMap.put("isFriend", 1);//是好友
			} else {
				rMap.put("isFriend", 0);//不是好友
			}

			return MsgUtil.success(rMap);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description: 添加好友界面搜索
	 * @Date: 2020/7/27 0027 18:00
	 */
	@ApiOperation(value = "添加好友界面搜索", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@GetMapping("searchNewFriend")
	public Object searchFriend(@ApiParam(name = "idAndPhone", value = "用户ID/电话") @RequestParam(required = true) Long idAndPhone) {
		try {
			Long userId = this.getCurrentUserIdApp();
			UserFriendDto friendDto;
			Map<String, Object> jsonMap = new HashMap<>();
			if (idAndPhone == userId) {
				return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL, "不能添加自己到通讯录");
			}
			User user = userService.getByIdAndPhone(idAndPhone);
			if (user == null) {
				return MsgUtil.failure(ResponseCode.ERROR10001);
			} else {
				Map<String, Object> pMap = new HashMap<>();
				pMap.put("uid", userId);
				pMap.put("fid", user.getId());
				friendDto = userFriendService.getByIdAndPhone(pMap);
				if (friendDto != null) {//是好友
					jsonMap.put("id", friendDto.getFid());
					jsonMap.put("nickName", friendDto.getNickName());
					jsonMap.put("headimgurl", friendDto.getHeadimgurl());
					jsonMap.put("sex", friendDto.getSex());
					jsonMap.put("signature", friendDto.getSignature());
					jsonMap.put("note", friendDto.getNote());
					jsonMap.put("isFriend", 1);
					return MsgUtil.success(jsonMap);
				} else {//不是好友
					jsonMap.put("id", user.getId());
					jsonMap.put("nickName", user.getNickName());
					jsonMap.put("headimgurl", user.getHeadimgurl());
					jsonMap.put("sex", user.getSex());
					jsonMap.put("signature", user.getSignature());
					jsonMap.put("isFriend", 0);
					return MsgUtil.success(jsonMap);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description: 搜索好友列表
	 * @Date: 2020/7/27 0027 18:08
	 */
	@ApiOperation(value = "搜索好友列表", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@GetMapping("searchOldFriend")
	public Object searchOldFriend(@ApiParam(name = "noteAndNickname", value = "备注/昵称") @RequestParam(required = false) String noteAndNickname) {
		try {
			Long userId = this.getCurrentUserIdApp();
			Map<String, Object> pMap = new HashMap<>();
			pMap.put("id", userId);
			pMap.put("noteAndNickname", noteAndNickname);
			List<UserFriendDto> userFriendDtos = userFriendService.getByNoteAndNickname(pMap);
			return MsgUtil.success(userFriendDtos);

		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description: 修改好友备注
	 * @Date: 2020/7/30 0030 11:44
	 */
	@ApiOperation(value = "修改好友备注", notes = "修改好友备注", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@RequestMapping(value = "edit/friendNote", method = RequestMethod.POST)
	public Object editFriendNote(@ApiParam(name = "fid", value = "好友id", required = true) @RequestParam Long fid,
	                             @ApiParam(name = "note", value = "备注", required = true) @RequestParam String note) {
		try {
			Long userId = this.getCurrentUserIdApp();
			User user = userService.getById(fid.toString());
			if (user != null) {
				UserFriend modify = new UserFriend();
				modify.setUid(userId);
				modify.setFid(fid);
				modify.setNote(note);
				modify.setModifyed(new Date());
				userFriendService.updateNoteByUidAndFid(modify);
			}
			return MsgUtil.success();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR, "修改好友备注失败");
	}

	/**
	 * @author: yl
	 * @Description: 拉黑/恢复好友
	 * @Date: 2020/7/30 0030 11:44
	 */
	@ApiOperation(value = "拉黑/恢复好友", notes = "拉黑/恢复好友", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@RequestMapping(value = "set/blacklist", method = RequestMethod.POST)
	public Object setIntoBlacklist(@ApiParam(name = "fid", value = "好友id", required = true) @RequestParam Long fid,
	                               @ApiParam(name = "state", value = "0恢复,1拉黑", required = true) @RequestParam Integer state) {
		try {
			Long userId = this.getCurrentUserIdApp();
			Map<String, Object> pMap = new HashMap<>();
			pMap.put("uid", userId);
			pMap.put("fid", fid);
			List<UserFriendDto> userFriendDtos = userFriendService.getByUidAndFid(pMap);
			if (userFriendDtos != null && userFriendDtos.size() > 0) {
				UserFriend modify = new UserFriend();
				modify.setId(userFriendDtos.get(0).getId());
				modify.setModifyed(new Date());
				//modify.setBlacklist(state);
				userFriendService.update(modify);
			}
			return MsgUtil.success();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * @author: yl
	 * @Description: 退群
	 * @Date: 2020/7/30 0030 11:45
	 */
	@ApiOperation(value = "退群", notes = "退群", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@RequestMapping(value = "exit", method = RequestMethod.POST)
	public Object exitGroup(@ApiParam(name = "gid", value = "群id", required = true) @RequestParam Long gid) {
		try {
			Long userId = this.getCurrentUserIdApp();
			Map<String, Object> pMap = new HashMap<>();
			pMap.put("uid", userId);
			pMap.put("gid", gid);
			groupMembersService.deleteMemberByUidAndGid(pMap);
			GroupUtil.synchGroupInfoCache(gid);
			return MsgUtil.success();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}
	
	
	/**
	 * @author: yl
	 * @Description: 手机通讯录匹配
	 * @Date: 2020/7/30 0030 11:45
	 */
	@ApiOperation(value = "手机通讯录匹配", notes = "手机通讯录匹配", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@RequestMapping(value = "phoneBookAddrMatch", method = RequestMethod.POST)
	public Object phoneBookAddrMatch(@RequestParam(required = true) String phones){
		try {
			JSONObject param = new JSONObject();
			Long userId = this.getCurrentUserIdApp();
			param.put("uid", userId);
			param.put("phones", phones);
			return userFriendService.phoneBookAddrMatch(param);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}
}
