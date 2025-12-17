package com.brsx.torocus.common.response;

import java.io.Serializable;

/**
 * 聊天消息模型
 *
 * @author Administrator
 */
public class WebSocketMsg implements Serializable {

    /**
     *
     */
    private static final long serialVersionUID = 1L;
    /**
     * pong 心跳消息 , customer_msg 客服消息 , group 群消息, private 个人消息
     **/
    private String type;

    private Object data;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }


}
