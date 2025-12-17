package com.brsx.torocus.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.resource.WebSocketResource;
import com.brsx.torocus.common.util.GroupUtil;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.ImChatMsgUtil;
import com.brsx.torocus.dto.GroupDto;
import com.brsx.torocus.dto.GroupMembersDto;
import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.model.GroupMsg;
import com.brsx.torocus.model.GroupUnpushMsg;
import com.brsx.torocus.model.PrivateMsg;
import com.brsx.torocus.service.*;
import com.brsx.torocus.task.LinkMsgTask;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.util.*;

@Service("chatMessageServiceImplRelease")
public class ChatMessageServiceImplRelease implements IChatMessageService {

    @Autowired
    private IPrivateMsgService privateMsgService;

    @Autowired
    private IUserFriendService userFriendService;

    @Autowired
    private IGroupMsgService groupMsgService;

    @Autowired
    private IGroupUnpushMsgService groupUnpushMsgService;

    @Autowired
    private ThreadPoolTaskScheduler threadPoolTaskScheduler;


    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {


        @SuppressWarnings("unchecked")
        Map<String, Object> loginUserInfo = (Map<String,Object>) session.getAttributes().get(WebSocketResource.SK_USER_INFO);
        String sessionId = (String) loginUserInfo.get("sessionId");
        boolean isActive = AppSessionResource.isActiveSession(sessionId);
        if(!isActive) {
            try {
                if (session != null) {
                    session.close(CloseStatus.NORMAL);
                }
                return;
            }catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        JSONObject receiveMsg = JSONObject.parseObject(message.getPayload());
        String type = receiveMsg.getString("type");
        JSONObject data = receiveMsg.getJSONObject("data");
        if (CommonConstants.WEB_SOCKET_MSG_TYPE_PONG.equals(type)) {
            try {
                WebSocketResource.sendMessage(session, ImChatMsgUtil.pongMessage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else if (CommonConstants.WEB_SOCKET_MSG_TYPE_PRIVATE.equals(type)) {
            try {
                Long senderId = Long.valueOf(data.getString("uid"));
                Long recipientId = Long.valueOf(data.getString("ruid"));
                Map<String, Object> pMap = new HashMap<String, Object>();
                pMap.put("uid", recipientId);
                pMap.put("fid", senderId);
                List<UserFriendDto> userFriendDtoList = userFriendService.getByUidAndFid(pMap);
                WebSocketSession rpSession = null;
                PrivateMsg privateMsg = new PrivateMsg();
                if(userFriendDtoList.size() > 0){
                    String msgType = data.getString("msgType");
                    String msg = data.getString("msg");
                    privateMsg.setUid(senderId);
                    privateMsg.setRuid(recipientId);
                    privateMsg.setCreated(new Date());
                    privateMsg.setType(msgType);
                    privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_FAIL);
                    privateMsg.setContent(msg);
                    privateMsgService.create(privateMsg);
                    data.put("msgId", privateMsg.getId());
                    data.put("created", privateMsg.getCreated());
                    rpSession = WebSocketResource.getSessionApp(recipientId.toString());
                }else {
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
                }
                if(rpSession != null) {
                    try {
                        WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.linkMessage(data));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }else {
                    String rSessionId = AppSessionResource.getSessionIdByUserId(recipientId.toString());
                    if(StringUtils.isNotBlank(rSessionId)){
                        Calendar c = Calendar.getInstance();
                        c.add(Calendar.SECOND,5);
                        threadPoolTaskScheduler.schedule(new LinkMsgTask(privateMsg.getId(),receiveMsg,1,I18nMessageUtil.getLocale()),c.getTime());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else if(CommonConstants.WEB_SOCKET_MSG_TYPE_GROUP.equals(type)) {
            Long senderId = Long.valueOf(data.getString("uid"));
            Long groupId = Long.valueOf(data.getString("groupId"));
            GroupDto groupDto = GroupUtil.getGroupInfoCache(groupId);
            boolean needSend = false;
            if(groupDto.getIsDel().intValue() == 1) {
                //当前群已删除
                needSend = true;
                data.put("msgType", CommonConstants.MESSAGE_TYPE_NOT_EXISTS_GROUPS);
                String notExistsGroupsTip = (String) SysConfigCache.getVal(SysConfigEnum.NOT_EXISTS_GROUPS_TIP.code());
                data.put("msg", StringUtils.isNotBlank(notExistsGroupsTip) ? notExistsGroupsTip : "当前群已经解散");
            }else {
                List<GroupMembersDto> members = groupDto.getMembers();
                if(members != null && members.size() > 0) {
                    boolean isExists = false;
                    for (GroupMembersDto groupMembersDto : members) {
                        if(senderId.longValue() == groupMembersDto.getUid().longValue()) {
                            isExists = true;
                        }
                    }
                    if(!isExists) {
                        //非群成员
                        needSend = true;
                        data.put("msgType", CommonConstants.MESSAGE_TYPE_NOT_EXISTS_GROUPS_MEMBERS);
                        String notExistsGroupsMembersTip = (String) SysConfigCache.getVal(SysConfigEnum.NOT_EXISTS_GROUPS_MEMBERS_TIP.code());
                        data.put("msg", StringUtils.isNotBlank(notExistsGroupsMembersTip) ? notExistsGroupsMembersTip : "你已经不是该群成员");
                    }
                }
            }
            if(needSend) {
                WebSocketSession rpSession = WebSocketResource.getSessionApp(senderId.toString());
                //推送到APP
                if(rpSession != null) {
                    try {
                        WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.groupMessage(data));
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                return;
            }
            String msgType = data.getString("msgType");
            String msg = data.getString("msg");
            if(CommonConstants.MESSAGE_TYPE_SEND_REDPACKETS.equals(msgType) && "[语音]".equals(msg)) {
                return;
            }
            GroupMsg groupMsg = new GroupMsg();
            groupMsg.setGroupId(groupId);
            groupMsg.setUid(senderId);
            groupMsg.setCreated(new Date());
            groupMsg.setContent(msg);
            groupMsg.setType(msgType);
            Long msgId = groupMsgService.saveGroupMsgLog(groupMsg);
            data.put("msgId", msgId);
            data.put("groupId", groupId);
            List<GroupMembersDto> members = groupDto.getMembers();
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
                            threadPoolTaskScheduler.schedule(new LinkMsgTask(groupMsg.getId(),receiveMsg,2,I18nMessageUtil.getLocale()),c.getTime());
                        }
                    }
                }
            }
        }else if (CommonConstants.WEB_SOCKET_MSG_TYPE_RD_GAME_SCORE_CHANGE.equals(type)) {
            /**String gameLogId = data.getString("gameLogId");
             String result = data.getString("result");
             Integer starScore = data.getInteger("starScore");
             Integer recScore = data.getInteger("recScore");
             Integer recScoreNew = 0;
             if ("W".equals(result)) {
             Integer recScoreTemp = RandomUtils.nextInt(recScore, starScore);
             recScoreNew = recScoreTemp + recScore;
             }else {
             recScoreNew = RandomUtils.nextInt(starScore+recScore, starScore+1000);
             }

             data.put("recScore", recScoreNew);
             System.out.println(data.toJSONString());
             try {
             WebSocketResource.sendMessage(session, ImChatMsgUtil.rdGameScoreChangeMessage(data));
             } catch (Exception e) {
             e.printStackTrace();
             }*/
        }else if (CommonConstants.WEB_SOCKET_MSG_TYPE_LINK.equals(type)) {
            try {
                String msgId = data.getString("msgId");
                String groupId = data.getString("groupId");
                if (groupId == null) {
                    PrivateMsg privateMsg = privateMsgService.getById(msgId);
                    privateMsg.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
                    privateMsgService.update(privateMsg);
                    WebSocketSession rpSession = WebSocketResource.getSessionApp(privateMsg.getRuid().toString());
                    if(rpSession != null) {
                        try {
                            WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.privateMessage(data));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }else {
                    String memberId = data.getString("memberId");
                    Map<String, Object> pMap = new HashMap<>();
                    pMap.put("msgId",msgId);
                    pMap.put("ruid",memberId);
                    GroupUnpushMsg groupUnpushMsg = groupUnpushMsgService.getByMap(pMap).get(0);
                    GroupUnpushMsg modify = new GroupUnpushMsg();
                    modify.setId(groupUnpushMsg.getId());
                    modify.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
                    modify.setModifyed(new Date());
                    groupUnpushMsgService.update(modify);
                    WebSocketSession rpSession = WebSocketResource.getSessionApp(memberId);
                    if(rpSession != null) {
                        try {
                            WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.groupMessage(data));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static Map<String,String> jsonToMap(JSONObject j){
        Map<String,String> map = new HashMap<>();
        Iterator it = j.keySet().iterator();
        while(it.hasNext()){
            String key = (String)it.next();
            Object o = j.get(key);
            String value = null;
            if(o instanceof String){
                value = (String)o;
            }else {
                value = o.toString();
            }
            map.put(key, value);
        }
        return map;
    }
}
