package com.brsx.torocus.common.resource;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SessionResource
 * date：2019年10月15日下午4:47:07
 */
public class AppSessionResource {

    private static final int CAPACITY = 256;

    private static final Map<String, Object> sessionmap = new ConcurrentHashMap<String, Object>(CAPACITY);

    @SuppressWarnings("unchecked")
    public static void activeSession(String sessionId) {
        Calendar expire = Calendar.getInstance();
        expire.add(Calendar.HOUR_OF_DAY, 24);
        Map<String, Object> sessionObj = (Map<String, Object>) sessionmap.get(sessionId);
        sessionObj.put("expire", expire.getTime());
        sessionmap.put(sessionId, sessionObj);
    }


    public static void removeSession(String sessionId) {
        sessionmap.remove(sessionId);
    }


    public static void putSession(String sessionId, Map<String, Object> obj) {
        sessionmap.put(sessionId, obj);
    }


    @SuppressWarnings("unchecked")
    public static Map<String, Object> getUserInfo(String sessionId) {
        Map<String, Object> sessionObj = null;

        Iterator<String> keyIt = sessionmap.keySet().iterator();
        while (keyIt.hasNext()) {
            String key = keyIt.next();

            if (sessionId.equals(key)) {
                sessionObj = (Map<String, Object>) sessionmap.get(sessionId);
            }
        }
        return sessionObj;
    }

    /**
     * 清除账号对应的会话标识,登陆后调用一次.防止同一账号登陆多个app
     *
     * @param userId
     * @return
     */
    @SuppressWarnings("unchecked")
    public static boolean removeSessionByUserId(String userId) {
        Iterator<String> keyIt = sessionmap.keySet().iterator();
        Map<String, Object> sessionObj = null;
        while (keyIt.hasNext()) {
            String key = keyIt.next();

            sessionObj = (Map<String, Object>) sessionmap.get(key);

            Object userIdObj = sessionObj.get("userId");
            if (userIdObj != null && userId.equals(userIdObj.toString())) {
                sessionmap.remove(key);
            }
        }

        return true;
    }


    /**
     * 通过userId获取到sessionId
     *
     * @param userId
     * @return
     */
    @SuppressWarnings("unchecked")
    public static String getSessionIdByUserId(String userId) {
        String sessionId = null;
        Iterator<String> keyIt = sessionmap.keySet().iterator();
        Map<String, Object> sessionObj = null;
        while (keyIt.hasNext()) {
            String key = keyIt.next();

            sessionObj = (Map<String, Object>) sessionmap.get(key);

            Object userIdObj = sessionObj.get("userId");
            if (userIdObj != null && userId.equals(userIdObj.toString())) {
                sessionId = (String) sessionObj.get("sessionId");
            }
        }
        return sessionId;
    }


    /**
     * 获取群成员在线数量
     *
     * @param memberIds 群成员id集合
     * @return
     */
    @SuppressWarnings("unchecked")
    public static int getGroupOnlineCount(List<String> memberIds) {
        int count = 0;

        for (String userId : memberIds) {

            Iterator<String> keyIt = sessionmap.keySet().iterator();
            Map<String, Object> sessionObj = null;
            while (keyIt.hasNext()) {
                String key = keyIt.next();

                sessionObj = (Map<String, Object>) sessionmap.get(key);

                Object userIdObj = sessionObj.get("userId");
                if (userIdObj != null && userId.equals(userIdObj.toString())) {
                    count++;
                }
            }

            sessionObj = null;
        }

        return count;
    }

    /**
     * 获取在线用户id
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static List<Long> getOnlineUserIds() {
        List<Long> userIdList = new ArrayList<>();
        Iterator<String> keyIt = sessionmap.keySet().iterator();
        Map<String, Object> sessionObj = null;
        while (keyIt.hasNext()) {
            String key = keyIt.next();
            sessionObj = (Map<String, Object>) sessionmap.get(key);
            Object userIdObj = sessionObj.get("userId");
            if (null != userIdObj) {
                userIdList.add((Long) userIdObj);
            }
        }
        return userIdList;
    }


    @SuppressWarnings("unchecked")
    public static boolean isActiveSession(String sessionId) {

        Map<String, Object> sessionObj = (Map<String, Object>) sessionmap.get(sessionId);

        if (sessionObj == null) {
            return false;
        }

        Date expire = (Date) sessionObj.get("expire");
        Date now = new Date();

        if (expire != null && expire.before(now)) {
            return false;
        }

        return true;
    }


    @SuppressWarnings("unchecked")
    public static void clearTimeOutSession() {

        Iterator<String> keyIt = sessionmap.keySet().iterator();

        while (keyIt.hasNext()) {
            String key = keyIt.next();
            Map<String, Object> sessionObj = (Map<String, Object>) sessionmap.get(key);

            if (sessionObj != null) {
                Date expire = (Date) sessionObj.get("expire");
                Date now = new Date();

                if (expire != null && expire.before(now)) {
                    sessionmap.remove(key);
                }
            }
        }
    }

}
