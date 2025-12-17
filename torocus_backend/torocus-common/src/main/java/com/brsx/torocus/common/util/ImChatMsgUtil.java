package com.brsx.torocus.common.util;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.response.WebSocketMsg;

import java.util.Date;

public class ImChatMsgUtil {


    public static String pongMessage() {

        WebSocketMsg msg = new WebSocketMsg();
        msg.setType(CommonConstants.WEB_SOCKET_MSG_TYPE_PONG);

        return JSONObject.toJSONString(msg);
    }

    public static String customerMessage(JSONObject data) {

        WebSocketMsg msg = new WebSocketMsg();
        msg.setType(CommonConstants.WEB_SOCKET_MSG_TYPE_CUSTOMER_MSG);
        //客服消息格式修改
        JSONObject cdata = new JSONObject();
        //id
        cdata.put("id", data.get("uid"));
        cdata.put("username", data.get("nickname"));
        cdata.put("originalType", data.get("type"));
        cdata.put("timestamp", new Date().getTime());
        cdata.put("type", "friend");
        cdata.put("msgType", data.get("msgType"));
        cdata.put("content", data.get("msg"));
        cdata.put("avatar", data.get("avatar"));
        msg.setData(cdata);
        return JSONObject.toJSONString(msg);
    }

    public static String groupMessage(Object data) {

        WebSocketMsg msg = new WebSocketMsg();
        msg.setType(CommonConstants.WEB_SOCKET_MSG_TYPE_GROUP);
        msg.setData(data);
        return JSONObject.toJSONString(msg);
    }

    public static String privateMessage(Object data) {

        WebSocketMsg msg = new WebSocketMsg();
        msg.setType(CommonConstants.WEB_SOCKET_MSG_TYPE_PRIVATE);
        msg.setData(data);
        return JSONObject.toJSONString(msg);
    }

    public static String linkMessage(Object data) {

        WebSocketMsg msg = new WebSocketMsg();
        msg.setType(CommonConstants.WEB_SOCKET_MSG_TYPE_LINK);
        msg.setData(data);
        return JSONObject.toJSONString(msg);
    }
    
    public static String rdGameScoreChangeMessage(Object data){
    	WebSocketMsg msg = new WebSocketMsg();
        msg.setType(CommonConstants.WEB_SOCKET_MSG_TYPE_RD_GAME_SCORE_CHANGE);
        msg.setData(data);
        return JSONObject.toJSONString(msg);
    }
}
