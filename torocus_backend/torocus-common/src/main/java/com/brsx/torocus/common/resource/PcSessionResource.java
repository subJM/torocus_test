package com.brsx.torocus.common.resource;

import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SessionResource
 * date：2019年10月15日下午4:47:07
 */
public class PcSessionResource {

    private static final Map<String, Object> sessionmap = new ConcurrentHashMap<String, Object>();

    @SuppressWarnings("unchecked")
    public static void activeSession(String sessionId) {
        Calendar expire = Calendar.getInstance();
        expire.add(Calendar.HOUR_OF_DAY, 2);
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
}
