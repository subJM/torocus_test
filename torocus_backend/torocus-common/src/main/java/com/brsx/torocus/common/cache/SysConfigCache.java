package com.brsx.torocus.common.cache;

import com.brsx.torocus.common.util.AppUtil;
import com.brsx.torocus.mapper.SysConfigMapper;
import com.brsx.torocus.model.SysConfig;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 启动时读取配置文件 放入缓存
 */
@Component
public class SysConfigCache {

    private static Map<String,Object> sysConfig = new ConcurrentHashMap<>();

    //@Resource
    //private SysConfigMapper sysConfigMapper;
    
    @PostConstruct
    public void init() {
    	/**
        List<SysConfig> sysConfigs = sysConfigMapper.selectByMap(new HashMap<String,Object>());
        if (CollectionUtils.isEmpty(sysConfigs)) {
            return;
        }

        for (SysConfig sysConfig : sysConfigs) {
            SysConfigCache.sysConfig.put(sysConfig.getKey(), sysConfig.getVal());
        }*/
        
        loadConfig();

    }

    @PreDestroy
    public void destroy() {
        //系统运行结束
        SysConfigCache.sysConfig = new HashMap<>();
    }

    public static Map<String, Object> getSysConfig() {
        return sysConfig;
    }

    public static void setSysConfig(Map<String, Object> sysConfig) {
        SysConfigCache.sysConfig = sysConfig;
    }

    public static Object getVal(String k){
    	
    	if (sysConfig.isEmpty()) {
			loadConfig();
		}
    	
        return SysConfigCache.sysConfig.get(k);
    }
    
    public static void loadConfig(){
    	List<SysConfig> sysConfigs = AppUtil.getBean(SysConfigMapper.class).selectByMap(new HashMap<String,Object>());
        if (CollectionUtils.isEmpty(sysConfigs)) {
            return;
        }

        for (SysConfig sysConfig : sysConfigs) {
            SysConfigCache.sysConfig.put(sysConfig.getKey(), sysConfig.getVal());
        }
    }
    
    public static void refresh(){
    	sysConfig.clear();
    }
}