package com.brsx.torocus.app.listener;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.service.IRedPacketsGroupService;
import com.brsx.torocus.service.IRedPacketsPrivateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {

    @Autowired
    private IRedPacketsPrivateService redPacketsPrivateService;

    @Autowired
    private IRedPacketsGroupService redPacketsGroupService;


    public RedisKeyExpirationListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }

    /**
     * 针对redis数据失效事件，进行数据处理
     * @param message
     * @param pattern
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        String expiredKey = message.toString();
        String redPacketId;
        if(expiredKey.contains(CommonConstants.PRIVATE_RED_PACKET_KEY)){
            redPacketId = expiredKey.replace(CommonConstants.PRIVATE_RED_PACKET_KEY, "");
            redPacketsPrivateService.handleRedPacketById(redPacketId);
        }else if(expiredKey.contains(CommonConstants.GROUP_RED_PACKET_KEY)){
            redPacketId = expiredKey.replace(CommonConstants.GROUP_RED_PACKET_KEY, "");
            redPacketsGroupService.handleRedPacketById(redPacketId);
        }
    }
}
