package com.brsx.torocus.common.resource;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * websocket资源类
 *
 * @author Administrator
 */
public class WebSocketResource {

    public static final String SESSION_ID = "sessionId";

    public static final String SK_USER_INFO = "sk_user_info";

    private static final int CAPACITY = 256;

    /**
     * app的会话会比较多,map初始化一定长度减少map扩容的几率
     **/
    private static final Map<String, Object> appSessionMap = new ConcurrentHashMap<String, Object>(CAPACITY);

    private static final Map<String, Object> pcSessionMap = new ConcurrentHashMap<String, Object>();


    public static Map<String, Object> getAppSessionMap() {
        return appSessionMap;
    }

    public static Map<String, Object> getPcSessionMap() {
        return pcSessionMap;
    }

    /**
     * 存储pc端session
     *
     * @param session
     */
    public static void putPcSession(WebSocketSession session) {
        @SuppressWarnings("unchecked")
        Map<String, Object> userInfo = (Map<String, Object>) session.getAttributes().get(SK_USER_INFO);
        String userId = userInfo.get("userId").toString();
        pcSessionMap.put(userId, session);
    }

    /**
     * 存储app端session
     *
     * @param session
     */
    public static void putAppSession(WebSocketSession session) {
        @SuppressWarnings("unchecked")
        Map<String, Object> userInfo = (Map<String, Object>) session.getAttributes().get(SK_USER_INFO);
        String userId = userInfo.get("userId").toString();
        appSessionMap.put(userId, session);
    }

    /**
     * 清理pc端session
     *
     * @param session
     */
    public static void removePcSession(WebSocketSession session) {
        @SuppressWarnings("unchecked")
        Map<String, Object> userInfo = (Map<String, Object>) session.getAttributes().get(SK_USER_INFO);
        String userId = userInfo.get("userId").toString();
        pcSessionMap.remove(userId);
    }

    /**
     * 清理app端session
     *
     * @param session
     */
    public static void removeAppSession(WebSocketSession session) {

        @SuppressWarnings("unchecked")
        Map<String, Object> userInfo = (Map<String, Object>) session.getAttributes().get(SK_USER_INFO);
        String userId = userInfo.get("userId").toString();
        appSessionMap.remove(userId);
    }

    /**
     * 通过userId清理app端session
     *
     * @param userId
     */
    public static void removeAppSessionByUserId(String userId) throws IOException {
        WebSocketSession session = getSessionApp(userId);
        if (session != null) {
            session.close(CloseStatus.NORMAL);
            removeAppSession(session);
        }
    }


    /**
     * 通过userId清理pc端session
     *
     * @param userId
     */
    public static void removePcSessionByUserId(String userId) throws IOException {
        WebSocketSession session = getSessionsPc(userId);
        if (session != null) {
            session.close(CloseStatus.NORMAL);
            removePcSession(session);
        }
    }

    /**
     * 获取 pc 端 所有 session 对象
     *
     * @return
     */
    public static List<WebSocketSession> getSessionsPc() {
        List<WebSocketSession> list = new ArrayList<WebSocketSession>();
        Set<String> keys = pcSessionMap.keySet();
        for (String key : keys) {
            WebSocketSession session = (WebSocketSession) pcSessionMap.get(key);
            list.add(session);
        }
        return list;
    }

    /**
     * 获取 pc 端 某个用户 session 对象
     *
     * @param userId
     * @return
     */
    public static WebSocketSession getSessionsPc(String userId) {
        return pcSessionMap.get(userId) == null ? null : (WebSocketSession) pcSessionMap.get(userId);
    }


    /**
     * 获取对应的 app 端 session 对象
     *
     * @param sessionId
     * @return
     */
    public static WebSocketSession getSessionApp(String userId) {
        return appSessionMap.get(userId) == null ? null : (WebSocketSession) appSessionMap.get(userId);
    }

    /**
     * 获取对应的 app 端 session 对象
     *
     * @return
     */
    public static List<WebSocketSession> getSessionApp() {
        List<WebSocketSession> list = new ArrayList<WebSocketSession>();
        Set<String> keys = appSessionMap.keySet();
        for (String key : keys) {
            WebSocketSession session = (WebSocketSession) appSessionMap.get(key);
            list.add(session);
        }
        return list;
    }

    /**
     * 获取对应的 app 端 用户集合
     *
     * @return
     */
    public static List<String> getSessionAppUserIds() {
        List<String> list = new ArrayList<String>();
        Set<String> keys = appSessionMap.keySet();
        for (String key : keys) {
            list.add(key);
        }
        return list;
    }

    /**
     * 获取对应的 pc 端 用户集合
     *
     * @return
     */
    public static List<String> getSessionPcUserIds() {
        List<String> list = new ArrayList<String>();
        Set<String> keys = pcSessionMap.keySet();
        for (String key : keys) {
            list.add(key);
        }
        return list;
    }


    /**
     * 发送消息
     *
     * @param session
     * @param message
     * @throws Exception
     */
    public static void sendMessage(WebSocketSession session, String message) throws Exception {
        TextMessage textMessage = new TextMessage(message);
        session.sendMessage(textMessage);
    }


    /**
     * 清理app无效会话
     */
    public static void removeAppExpireSession() {
        Set<String> keys = appSessionMap.keySet();
        for (String key : keys) {
            WebSocketSession session = (WebSocketSession) appSessionMap.get(key);

            if (null == session) {
                continue;
            }
            if (!session.isOpen()) {
                appSessionMap.remove(key);
            }
        }
    }

    /**
     * 清理pc无效会话
     */
    public static void removePcExpireSession() {
        Set<String> keys = pcSessionMap.keySet();
        for (String key : keys) {
            WebSocketSession session = (WebSocketSession) pcSessionMap.get(key);

            if (null == session) {
                continue;
            }
            if (!session.isOpen()) {
                pcSessionMap.remove(key);
            }
        }
    }

}
