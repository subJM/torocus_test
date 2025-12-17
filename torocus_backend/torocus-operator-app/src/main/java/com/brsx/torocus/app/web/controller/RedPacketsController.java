package com.brsx.torocus.app.web.controller;


import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.constant.GroupConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.resource.WebSocketResource;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.*;
import com.brsx.torocus.dto.GroupDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.*;
import com.brsx.torocus.task.LinkMsgTask;
import com.brsx.torocus.vo.SendGroupRedPacketsVO;
import com.brsx.torocus.vo.SendPrivateRedPacketsVO;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.socket.WebSocketSession;

import java.math.BigDecimal;
import java.util.*;

@Api(tags = "发红包")
@RestController
@RequestMapping("redPackets")
public class RedPacketsController extends BaseController {

    @Autowired
    private IUserWalletService userWalletService;

    @Autowired
    private IPrivateMsgService privateMsgService;

    @Autowired
    private IUserFriendService userFriendService;

    @Autowired
    private IGroupMsgService groupMsgService;

    @Autowired
    private IRedPacketsPrivateService redPacketsPrivateService;

    @Autowired
    private IRedPacketsGroupService redPacketsGroupService;

    @Autowired
    private IUserService userService;

    @Autowired
    private IRedPacketsGroupDetailService redPacketsGroupDetailService;

    @Autowired
    private ThreadPoolTaskScheduler threadPoolTaskScheduler;


    /**
     * 发送个人红包
     * @param sendPrivateRedPacketsVO
     * @return
     */
    @ApiOperation(value = "发送个人红包", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("send/private")
    public Object sendPrivateRedPackets(@RequestBody SendPrivateRedPacketsVO sendPrivateRedPacketsVO){
        try {
            String showRedPacket = (String) SysConfigCache.getVal(SysConfigEnum.SHOW_REDPACKET_PRIVATE.code());
            if(CommonConstants.RED_PACKET_OFF.equals(showRedPacket)){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("no_send_red_packet"));
            }
            //输入的红包金额
            BigDecimal redPacketsAmount = new BigDecimal(sendPrivateRedPacketsVO.getRedPacketsAmount());
            //限制红包金额
            String privateRedpacketMinValueStr = (String) SysConfigCache.getVal(SysConfigEnum.PRIVATE_REDPACKET_MIN_VALUE.code());//最小金额
            String privateRedpacketMaxValueStr = (String) SysConfigCache.getVal(SysConfigEnum.PRIVATE_REDPACKET_MAX_VALUE.code());//最大金额
            BigDecimal privateRedpacketMinValue = new BigDecimal(privateRedpacketMinValueStr);
            BigDecimal privateRedpacketMaxValue = new BigDecimal(privateRedpacketMaxValueStr);
            if(redPacketsAmount.compareTo(privateRedpacketMinValue) < 0 || redPacketsAmount.compareTo(privateRedpacketMaxValue) > 0){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("red_packet_amount_wrong"));
            }
            Long senderId = this.getCurrentUserIdApp();
            Long recipientId = sendPrivateRedPacketsVO.getRecipientId();
            Map<String, Object> pMap = new HashMap<String, Object>();
            pMap.put("uid", recipientId);
            pMap.put("fid", senderId);
            PrivateMsg privateMsg = new PrivateMsg();
            WebSocketSession rpSession = null;
            JSONObject bigData = new JSONObject();
            bigData.put("type",CommonConstants.WEB_SOCKET_MSG_TYPE_PRIVATE);
            JSONObject data = new JSONObject();
            List<UserFriendDto> userFriendDtoList = userFriendService.getByUidAndFid(pMap);
            if(userFriendDtoList.size() == 0){
                String notFriendsTip = (String) SysConfigCache.getVal(SysConfigEnum.NOT_FRIENDS_TIP.code());
                privateMsg.setContent(notFriendsTip != null ? notFriendsTip : "你还不是他（她）朋友。请先发送朋友验证请求，对方验证通过后，才能聊天。");
                privateMsg.setUid(recipientId);
                privateMsg.setRuid(senderId);
                privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                privateMsg.setCreated(new Date());
                privateMsg.setType(CommonConstants.MESSAGE_TYPE_NOT_FRIENDS);
                privateMsgService.create(privateMsg);
                rpSession = WebSocketResource.getSessionApp(senderId.toString());
                data.put("senderId", recipientId);
                data.put("recipientId", senderId);
                data.put("msgId", privateMsg.getId());
                data.put("msgType", privateMsg.getType());
                data.put("msg", privateMsg.getContent());
                data.put("created", privateMsg.getCreated());
            }else{
                privateMsg.setUid(senderId);
                privateMsg.setRuid(recipientId);
                privateMsg.setCreated(new Date());
                privateMsg.setType(CommonConstants.MESSAGE_TYPE_SEND_REDPACKETS);
                privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                privateMsg.setContent(sendPrivateRedPacketsVO.getMsg());
                Map<String, Object> tMap = privateMsgService.saveMessageAndRedPackets(privateMsg,redPacketsAmount);
                boolean success = (boolean) tMap.get("success");
                if(!success){
                    return MsgUtil.failure(ResponseCode.INS_BALANCE);
                }else {
                    PrivateMsg msgObj = (PrivateMsg) tMap.get("privateMsg");
                    RedPacketsPrivate redPacketsPrivate = (RedPacketsPrivate) tMap.get("redPacketsPrivate");
                    data.put("uid", msgObj.getUid());
                    data.put("ruid", msgObj.getRuid());
                    data.put("msgId", msgObj.getId());
                    data.put("msgType", msgObj.getType());
                    data.put("msg", msgObj.getContent());
                    data.put("created", msgObj.getCreated());
                    data.put("redPackets", redPacketsPrivate);
                    bigData.put("data",data);
                    rpSession = WebSocketResource.getSessionApp(recipientId.toString());
                    if(rpSession != null) {
                        /*
                        WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.privateMessage(data));
                        //更新推送状态
                        PrivateMsg modify = new PrivateMsg();
                        modify.setId(msgObj.getId());
                        modify.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
                        modify.setModifyed(new Date());
                        privateMsgService.update(modify);
                        */
                        WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.linkMessage(data));
                    }else {
                        String rSessionId = AppSessionResource.getSessionIdByUserId(recipientId.toString());
                        if(StringUtils.isNotBlank(rSessionId)){
                            Calendar c = Calendar.getInstance();
                            c.add(Calendar.SECOND,5);
                            threadPoolTaskScheduler.schedule(new LinkMsgTask(privateMsg.getId(),bigData,1,I18nMessageUtil.getLocale()),c.getTime());
                        }
                    }
                    return MsgUtil.success(data);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


    /**
     * 群里发红包
     * @param sendGroupRedPacketsVO
     * @return
     */
    @ApiOperation(value = "发送群红包", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("send/group")
    public Object sendGroupRedPackets(@RequestBody SendGroupRedPacketsVO sendGroupRedPacketsVO){
        try {
            String showRedPacket = (String) SysConfigCache.getVal(SysConfigEnum.SHOW_REDPACKET_GROUP.code());
            if(CommonConstants.RED_PACKET_OFF.equals(showRedPacket)){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("no_send_red_packet"));
            }
            //输入的红包金额
            BigDecimal redPacketsAmount = new BigDecimal(sendGroupRedPacketsVO.getRedPacketsAmount());
            //限制红包金额
            String groupRedpacketMinValueStr = (String) SysConfigCache.getVal(SysConfigEnum.GROUP_REDPACKET_MIN_VALUE.code());//最小金额
            String groupRedpacketMaxValueStr = (String) SysConfigCache.getVal(SysConfigEnum.GROUP_REDPACKET_MAX_VALUE.code());//最大金额
            BigDecimal groupRedpacketMinValue = new BigDecimal(groupRedpacketMinValueStr);
            BigDecimal groupRedpacketMaxValue = new BigDecimal(groupRedpacketMaxValueStr);
            if(redPacketsAmount.compareTo(groupRedpacketMinValue) < 0 || redPacketsAmount.compareTo(groupRedpacketMaxValue) > 0){
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("red_packet_amount_wrong"));
            }
            Long senderId = sendGroupRedPacketsVO.getSenderId();
            Long groupId = sendGroupRedPacketsVO.getGroupId();
            GroupDto groupDto = GroupUtil.getGroupInfoCache(groupId);
            if(groupDto.getIsDel().intValue() == 1) {
                return MsgUtil.failure(ResponseCode.GROUP_DEL);
            }
            List<GroupMembersDto> members = groupDto.getMembers();
            if(members != null && members.size() > 0) {
                boolean isExists = false;
                for (Iterator<GroupMembersDto> it = members.iterator();it.hasNext();) {
                    GroupMembersDto groupMembersDto = it.next();
                    if(senderId.longValue() == groupMembersDto.getUid().longValue()) {
                        isExists = true;
                        break;
                    }
                }
                if(!isExists) {
                    return MsgUtil.failure(ResponseCode.NO_GROUP_MEMBER);
                }
            }
            JSONObject bigData = new JSONObject();
            bigData.put("type",CommonConstants.WEB_SOCKET_MSG_TYPE_GROUP);
            JSONObject data = new JSONObject();
            GroupMsg groupMsg = new GroupMsg();
            groupMsg.setGroupId(groupId);
            groupMsg.setUid(senderId);
            groupMsg.setCreated(new Date());
            groupMsg.setContent(sendGroupRedPacketsVO.getMsg());
            groupMsg.setType(CommonConstants.MESSAGE_TYPE_SEND_REDPACKETS);
            Map<String,Object> pMap = new HashMap<String,Object>();
            pMap.put("redPacketsNum", sendGroupRedPacketsVO.getRedPacketsNum());
            pMap.put("redPacketsType", sendGroupRedPacketsVO.getRedPacketsType());
            pMap.put("redPacketsAmount", sendGroupRedPacketsVO.getRedPacketsAmount());
            pMap.put("thunderValues", sendGroupRedPacketsVO.getThunderValues());
            pMap.put("redPacketsOdds", sendGroupRedPacketsVO.getRedPacketsOdds());
            Map<String, Object> tMap = groupMsgService.saveMessageAndRedPackets(groupMsg,pMap,members);
            boolean success = (boolean) tMap.get("success");
            if(!success){
                return MsgUtil.failure(ResponseCode.INS_BALANCE);
            }else {
                GroupMsg msgObj = (GroupMsg) tMap.get("groupMsg");
                RedPacketsGroup redPacketsGroup = (RedPacketsGroup) tMap.get("redPacketsGroup");
                data.put("uid", msgObj.getUid());
                data.put("msgId", msgObj.getId());
                data.put("msgType", msgObj.getType());
                data.put("msg", msgObj.getContent());
                data.put("created", msgObj.getCreated());
                data.put("redPackets", redPacketsGroup);
                data.put("groupId", groupId);
                bigData.put("data",data);
                for (GroupMembersDto dto : members){
                    Long rUid = dto.getUid();
                    if (rUid.longValue() != senderId.longValue()) {
                        WebSocketSession rpSession = WebSocketResource.getSessionApp(rUid.toString());
                        if (rpSession != null) {
                            data.put("memberId",rUid);
                            try {
                                WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.linkMessage(data));
                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }else {
                            String rSessionId = AppSessionResource.getSessionIdByUserId(rUid.toString());
                            if(StringUtils.isNotBlank(rSessionId)){
                                Calendar c = Calendar.getInstance();
                                c.add(Calendar.SECOND,5);
                                threadPoolTaskScheduler.schedule(new LinkMsgTask(groupMsg.getId(),bigData,2,I18nMessageUtil.getLocale()),c.getTime());
                            }
                        }
                    }
                }
                return MsgUtil.success(data);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * 领取个人红包
     * @param redPacketId
     * @return
     */
    @ApiOperation(value = "领取个人红包", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("receive/private")
    public Object privateReceive(@ApiParam(name = "redPacketId",value = "红包id",required = true) @RequestParam String redPacketId){
        Map<String,Object> rMap = new HashMap<String,Object>();
        try {
            Long userId = this.getCurrentUserIdApp();
            RedPacketsPrivate redPackets = redPacketsPrivateService.getById(redPacketId);
            if(!userId.equals(redPackets.getRuid())) {
                rMap.put("msg", "不是红包指定接收人");
                rMap.put("code", "201");
                return rMap;
            }else if(CommonConstants.PRIVATE_REDPACKETS_STATE_RECEIVE.equals(redPackets.getStatus())) {
                rMap.put("msg", "红包已领取");
                rMap.put("code", "203");
                return rMap;
            }else if(CommonConstants.PRIVATE_REDPACKETS_STATE_EXPIRE.equals(redPackets.getStatus())) {
                rMap.put("msg", "红包已过期");
                rMap.put("code", "202");
                return rMap;
            }else if(CommonConstants.PRIVATE_REDPACKETS_STATE_WAIT.equals(redPackets.getStatus())) {
                redPacketsPrivateService.receiveRedPackets(redPackets);
                rMap.put("msg", "领取成功");
                rMap.put("code", "200");
                return rMap;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        rMap.put("msg", "未知异常");
        rMap.put("code", "204");
        return rMap;
    }

    /**
     * 领取群红包
     * @param groupId
     * @param redPacketId
     * @return
     */
    @ApiOperation(value = "领取群红包", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping("group/rob")
    public Object groupRob(@ApiParam(name = "groupId",value = "群id",required = true) @RequestParam Long groupId,
                           @ApiParam(name = "redPacketId",value = "红包id",required = true) @RequestParam String redPacketId){
        try {
            Map<String,Object> rMap = new HashMap<String,Object>();
            Long userId = this.getCurrentUserIdApp();
            RedPacketsGroup redPacketsGroup = redPacketsGroupService.getById(redPacketId);
            String redPacketStatus = redPacketsGroup.getStatus();
            if(CommonConstants.GROUP_REDPACKETS_STATE_ALLRECEIVE.equals(redPacketStatus)) {
                rMap.put("msg", "红包已领完");
                rMap.put("code", "203");
                return rMap;
            }else if(CommonConstants.GROUP_REDPACKETS_STATE_EXPIRE.equals(redPacketStatus)) {
                rMap.put("msg", "红包已过期");
                rMap.put("code", "204");
                return rMap;
            }else {
                String redPacketType = redPacketsGroup.getType();
                if(CommonConstants.RED_PACKET_THUNDER.equals(redPacketType)){
                    UserWallet userWallet = userWalletService.getById(userId.toString());
                    BigDecimal amount = redPacketsGroup.getAmount();
                    BigDecimal odds = redPacketsGroup.getOdds();
                    BigDecimal balance = userWallet.getBalance();
                    BigDecimal frozenAmount = userWallet.getFrozenAmount();
                    BigDecimal usableBalance = balance.subtract(frozenAmount);
                    if(usableBalance.compareTo(amount.multiply(odds)) < 0){
                        return MsgUtil.failure(ResponseCode.INS_BALANCE);
                    }
                }
                int flag = redPacketsGroupService.receiveGroupRedPackets(userId, redPacketsGroup);
                if(flag == 1){
                    rMap.put("msg", "领取成功");
                    rMap.put("code", "200");
                }else if(flag == -1){
                    rMap.put("msg", "红包已领完");
                    rMap.put("code", "201");
                }else {
                    rMap.put("msg", "系统异常");
                    rMap.put("code", "202");
                }
                return rMap;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**************************************************************************群红包领取详情****************************************************************************/
    /**
     * 获取红包领取信息
     */
    @ApiOperation(value = "领取群红包", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @RequestMapping(value = "receive/detail",method = RequestMethod.GET)
    public Object groupRedPacketsReceiveDetail(@ApiParam(name = "msgType",value = "消息类型(单聊还是群聊)",required = true) @RequestParam String msgType,
                                               @ApiParam(name = "redPacketsId",value = "红包id",required = true) @RequestParam String redPacketsId){
        try {
            Long readyReceiveId = getCurrentUserIdApp();
            Map<String,Object> rMap = new HashMap<>();
            if(CommonConstants.WEB_SOCKET_MSG_TYPE_PRIVATE.equals(msgType)) {
                RedPacketsPrivate redPackets = redPacketsPrivateService.getRedPacketsById(Long.valueOf(redPacketsId));
                Long uid = redPackets.getUid();
                User user = userService.getById(uid.toString());
                rMap.put("redPackets", redPackets);
                rMap.put("id", user.getId());
                rMap.put("phone", user.getPhone());
                rMap.put("nickname", user.getNickName());
                rMap.put("headUrl", user.getHeadimgurl());
            }else if(CommonConstants.WEB_SOCKET_MSG_TYPE_GROUP.equals(msgType)) {
                int isReceive = 0;
                RedPacketsGroup redPackets = redPacketsGroupService.getRedPacketsById(Long.valueOf(redPacketsId));
                //当前如果是发包人
                Boolean isSender = readyReceiveId.longValue() == redPackets.getUid().longValue();
                if(GroupConstants.GROUP_REDPACKET_TYPE_THUNDER.equals(redPackets.getType())) {
                    BigDecimal amount = redPackets.getAmount();
                    BigDecimal odds = redPackets.getOdds();
                    BigDecimal oddsAmount = amount.multiply(odds);
                    UserWallet userWallet = userWalletService.getUserWalletByUid(readyReceiveId);
                    BigDecimal balance = userWallet.getBalance();
                    if(!isSender && balance.compareTo(oddsAmount) < 0) {
                        return MsgUtil.failure(ResponseCode.INS_BALANCE);
                    }
                }
                List<Map<String,Object>> users = new ArrayList<>();
                if (!GroupConstants.GROUP_REDPACKET_STATE_WAIT.equals(redPackets.getStatus())) {
                    List<RedPacketsGroupDetail> redPacketsGetDetails = redPacketsGroupDetailService.getDetailByRedPacketsId(redPackets.getId());
                    for (RedPacketsGroupDetail groupRedPacketsDetail : redPacketsGetDetails) {
                        Long ruid = groupRedPacketsDetail.getRuid();
                        if(ruid.equals(readyReceiveId)) {
                            isReceive = 1;
                        }
                        User user = userService.getById(ruid.toString());
                        Map<String, Object> userMap = new HashMap<String,Object>();
                        userMap.put("amount", groupRedPacketsDetail.getAmount());
                        userMap.put("createTime", groupRedPacketsDetail.getCreated());
                        userMap.put("id", user.getId());
                        userMap.put("phone", user.getPhone());
                        userMap.put("nickname", user.getNickName());
                        userMap.put("headUrl", user.getHeadimgurl());
                        userMap.put("isThundered", groupRedPacketsDetail.getIsStepOnThunder());
                        userMap.put("oddAmount", groupRedPacketsDetail.getOddsAmount());
                        users.add(userMap);
                    }
                    rMap.put("users", users);
                }
                rMap.put("isReceive", isReceive);
                rMap.put("redPackets", redPackets);
            }
            return MsgUtil.success(rMap);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }
}
