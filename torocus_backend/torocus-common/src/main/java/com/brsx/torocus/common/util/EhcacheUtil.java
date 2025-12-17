package com.brsx.torocus.common.util;

import net.sf.ehcache.Cache;
import net.sf.ehcache.CacheManager;
import net.sf.ehcache.Element;
import org.springframework.cache.ehcache.EhCacheCacheManager;

public class EhcacheUtil {


    public static void put(String cacheKey, String key, Object data) {
        EhCacheCacheManager ehCacheCacheManager = AppUtil.getBean(EhCacheCacheManager.class);
        CacheManager cacheManager = ehCacheCacheManager.getCacheManager();

        Cache cache = cacheManager.getCache(cacheKey);
        Element element = new Element(key, data);
        cache.put(element);
        cache.flush();
    }

    public static void remove(String cacheKey, String key) {
        EhCacheCacheManager ehCacheCacheManager = AppUtil.getBean(EhCacheCacheManager.class);
        CacheManager cacheManager = ehCacheCacheManager.getCacheManager();

        Cache cache = cacheManager.getCache(cacheKey);
        cache.remove(key);
        cache.flush();
    }
}
