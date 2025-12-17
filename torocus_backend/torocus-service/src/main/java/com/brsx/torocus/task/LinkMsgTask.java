package com.brsx.torocus.task;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.util.AppUtil;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.jpush.JpushClientUtil;
import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.model.GroupMsg;
import com.brsx.torocus.model.GroupUnpushMsg;
import com.brsx.torocus.model.PrivateMsg;
import com.brsx.torocus.model.User;
import com.brsx.torocus.service.*;
import com.brsx.torocus.model.UserDeviceToken;
import com.brsx.torocus.service.IFcmPushService;
import com.brsx.torocus.service.IUserDeviceTokenService;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

public class LinkMsgTask implements Runnable{


    private Long msgId;

    private JSONObject data;

    private Integer msgFrom;

    private Locale locale;

    private IPrivateMsgService privateMsgService = (IPrivateMsgService)AppUtil.getBean("privateMsgService");

    private IGroupMsgService groupMsgService = (IGroupMsgService)AppUtil.getBean("groupMsgService");

    private IGroupUnpushMsgService groupUnpushMsgService = (IGroupUnpushMsgService)AppUtil.getBean("groupUnpushMsgService");

    private IUserService userService = (IUserService)AppUtil.getBean("userService");

    private IUserFriendService userFriendService = (IUserFriendService)AppUtil.getBean("userFriendService");
    private IUserDeviceTokenService userDeviceTokenService = (IUserDeviceTokenService)AppUtil.getBean("userDeviceTokenService");
    private IFcmPushService fcmPushService = (IFcmPushService)AppUtil.getBean("fcmPushService");

    public LinkMsgTask(Long msgId,JSONObject data,Integer msgFrom,Locale locale) {
        this.msgId = msgId;
        this.data = data;
        this.msgFrom = msgFrom;
        this.locale = locale;
    }

    @Override
    public void run() {
        I18nMessageUtil.initCurrentEvn(locale);
        if(msgFrom == 1){
            PrivateMsg privateMsg = privateMsgService.getById(msgId.toString());
            String username = null;
            Long uid = privateMsg.getUid();
            Long ruid = privateMsg.getRuid();
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("uid",ruid);
            pMap.put("fid",uid);
            List<UserFriendDto> list = userFriendService.getByUidAndFid(pMap);
            if(list.size() > 0){
                UserFriendDto userFriendDto = list.get(0);
                String note = userFriendDto.getNote();
                if(StringUtils.isNotBlank(note)){
                    username = note;
                }
            }
            if(username == null){
                User sender = userService.getById(uid.toString());
                username = sender.getNickName();
            }
            if(privateMsg.getIsPush().intValue() == 0){
                Long toUid = privateMsg.getRuid();
                //推送自定义参数
                Map params = new HashMap();
                params.put("data", data.toJSONString());
                String sendMsg = username + " : ";
                if(CommonConstants.MESSAGE_TYPE_TEXT.equals(privateMsg.getType())){
                    sendMsg = sendMsg + privateMsg.getContent();
                }else {
                    sendMsg = sendMsg + I18nMessageUtil.getI18nMsg("you_have_new_msg");
                }
                // 用户离线（无 session）时，使用 FCM 推送
                String sess = AppSessionResource.getSessionIdByUserId(toUid.toString());
                if (StringUtils.isBlank(sess)) {
                    java.util.List<UserDeviceToken> tokens = userDeviceTokenService.getByUid(toUid);
                    if (tokens != null) {
                        for (UserDeviceToken t : tokens) {
                            fcmPushService.sendToToken(t.getToken(), "Torocus", sendMsg, params);
                        }
                    }
                }
                /*
                if (rand > 0 || rios > 0) {
                    PrivateMsg modify = new PrivateMsg();
                    modify.setId(msgId);
                    modify.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
                    modify.setModifyed(new Date());
                    privateMsgService.update(modify);
                }
                */
            }
        }else if (msgFrom == 2){
            GroupMsg groupMsg = groupMsgService.getById(msgId.toString());
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("msgId",msgId);
            pMap.put("isPush",0);
            //推送自定义参数
            Map params = new HashMap();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("data",data);
            params.put("data", data.toJSONString());
            List<GroupUnpushMsg> msgs = groupUnpushMsgService.getByMap(pMap);
            if(msgs.size() > 0){
                String sendMsg;
                if(CommonConstants.MESSAGE_TYPE_TEXT.equals(groupMsg.getType())){
                    sendMsg = groupMsg.getContent();
                }else {
                    sendMsg = I18nMessageUtil.getI18nMsg("you_have_new_msg");
                }
                for (GroupUnpushMsg groupUnpushMsg : msgs){
                    Long rUid = groupUnpushMsg.getRuid();
                    String rSessionId = AppSessionResource.getSessionIdByUserId(rUid.toString());
                    if(StringUtils.isBlank(rSessionId)){
                        java.util.List<UserDeviceToken> tokens = userDeviceTokenService.getByUid(rUid);
                        if (tokens != null) {
                            for (UserDeviceToken t : tokens) {
                                fcmPushService.sendToToken(t.getToken(), "Torocus", sendMsg, params);
                            }
                        }
                        /*
                        if (rand > 0 || rios > 0) {
                            GroupUnpushMsg modify = new GroupUnpushMsg();
                            modify.setId(groupUnpushMsg.getId());
                            modify.setIsPush(CommonConstants.MESSAGE_PUSH_STATUS_SUCCESS);
                            modify.setModifyed(new Date());
                            groupUnpushMsgService.update(modify);
                        }
                        */
                    }
                }

            }
        }

    }
}
