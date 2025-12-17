package com.brsx.torocus.common.util;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 全局变量工具类
 */
public class IGlobalVariableUtil {

    /**
     * 数据集合
     */
    private static Map<String,Object> VARIABLE_MAP = new ConcurrentHashMap();
    /**
     * 时效
     */
    private static Map<String,Long> VARIABLE_MAP_AGING = new ConcurrentHashMap();

    /**
     * 时效默认10分钟
     */
    private static long AGING = 1000*60*30;

    /**
     * 最大值
     */
    private static int MAX_SIZE = 1000;

    public static void setUp(long aging, int maxSize){
        IGlobalVariableUtil.AGING = aging;
        IGlobalVariableUtil.MAX_SIZE = maxSize;
    }

    /**
     * 获取指定的value，如果key不存在或者已过期，则返回null
     * @param key
     * @return
     */
    public static Object get(String key) {

        //取的时候清理一次
        cleanStaleData();

        if (!VARIABLE_MAP.containsKey(key)) {
            return null;
        }

        return VARIABLE_MAP.get(key);
    }

    /**
     * 设置value 没有时效
     * @param key
     * @param value
     */
    public static void set(String key, Object value) {
        //设置时候清理一次
        cleanStaleData();
        int curSize = VARIABLE_MAP.size();
        if(curSize == MAX_SIZE){
            return;
        }
        VARIABLE_MAP.put(key, value);
    }

    /**
     * 设置value 有时效
     * @param key
     * @param value
     */
    public static void setForAWhile(String key, Object value) {
        //设置时候清理一次
        cleanStaleData();
        int curSize = VARIABLE_MAP.size();
        if(curSize == MAX_SIZE){
            return;
        }
        VARIABLE_MAP.put(key, value);
        VARIABLE_MAP_AGING.put(key, System.currentTimeMillis());
    }


    /**
     * 设置value
     * @param key
     */
    public static void remove(String key) {
        VARIABLE_MAP.remove(key);
        if(VARIABLE_MAP_AGING.containsKey(key)){
            VARIABLE_MAP_AGING.remove(key);
        }
        //设置时候清理一次
        cleanStaleData();
    }

    /**
     * 清理过期
     */
    public static void cleanStaleData() {
        final long expireTime = System.currentTimeMillis() - AGING;
        if (VARIABLE_MAP.size() > 0) { // 清除过期数据
            new Thread(new Runnable() {
                public void run() {
                    // 此处若使用foreach进行循环遍历，删除过期数据，会抛出java.util.ConcurrentModificationException异常
                    Iterator<Map.Entry<String, Object>> iterator = VARIABLE_MAP.entrySet().iterator();
                    while (iterator.hasNext()) {
                        Map.Entry<String, Object> entry = iterator.next();
                        String key = entry.getKey();
                        if (VARIABLE_MAP_AGING.containsKey(key)) {
                            long createTime = VARIABLE_MAP_AGING.get(key);
                            if (expireTime > createTime) {
                                iterator.remove();
                                VARIABLE_MAP_AGING.remove(entry.getKey());
                            }
                        }
                    }
                }
            }).start();
        }
    }

    /**
     * key是否存在
     * @param key
     * @return
     */
    public static boolean isExist(String key) {
        return VARIABLE_MAP.containsKey(key);
    }

}
