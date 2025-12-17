package com.brsx.torocus.task;

import com.brsx.torocus.common.util.jpush.JpushClientUtil;
import com.brsx.torocus.model.UserDeviceToken;
import com.brsx.torocus.service.IFcmPushService;
import com.brsx.torocus.model.UserPushLog;
import com.brsx.torocus.service.IUserPushLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 
 * 描述: 发送push消息
 * @author colonel_zhou
 * 2020 年 上午11:24:01
 * @name:SendPushTask
 */
public class SendPushTask implements Runnable {

	private Logger logger = LoggerFactory.getLogger(SendPushTask.class);

	private Long uid;

	private Long phone;

	private IUserPushLogService userPushLogService;

	public SendPushTask(){}

	public SendPushTask(Long uid, Long phone, IUserPushLogService userPushLogService){
		this.uid = uid;
		this.phone = phone;
		this.userPushLogService = userPushLogService;
	}

    @Override
	public void run() {
		List<UserPushLog> userPushLogs = userPushLogService.getByUidOrderByCreateTimeAsc(uid);
		if (userPushLogs.size() > 0) {
			List<Long> modifyList = new ArrayList<Long>();
            for (UserPushLog userPushLog : userPushLogs) {
                boolean delivered = false;
                try {
                    IFcmPushService fcm = (IFcmPushService) com.brsx.torocus.common.util.AppUtil.getBean("fcmPushService");
                    com.brsx.torocus.service.IUserDeviceTokenService tokenSvc = (com.brsx.torocus.service.IUserDeviceTokenService) com.brsx.torocus.common.util.AppUtil.getBean("userDeviceTokenService");
                    java.util.List<UserDeviceToken> tokens = tokenSvc.getByUid(uid);
                    if (tokens != null && !tokens.isEmpty()) {
                        for (UserDeviceToken t : tokens) {
                            fcm.sendToToken(t.getToken(), "Torocus", userPushLog.getContent(), new HashMap<String,String>());
                        }
                        delivered = true; // 认为已投递
                    }
                } catch (Exception ignore) { }

                if (!delivered) {
                    int rand = JpushClientUtil.sendMsgByAliasAndroid(phone.toString(), userPushLog.getContent(), new HashMap<String,String>());
                    int rios = JpushClientUtil.sendMsgByAliasIos(phone.toString(), userPushLog.getContent(), new HashMap<String,String>());
                    delivered = (rand > 0 || rios > 0);
                }

                if (delivered) {
                    modifyList.add(userPushLog.getId());
                }
            }
			if(modifyList.size() > 0){
				userPushLogService.modifyBatch(modifyList);
			}
		}
	}

}
