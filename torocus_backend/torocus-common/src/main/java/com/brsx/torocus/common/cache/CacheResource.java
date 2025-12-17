package com.brsx.torocus.common.cache;

import com.brsx.torocus.common.util.AppUtil;
import com.brsx.torocus.mapper.SysFileRuleMapper;
import com.brsx.torocus.model.SysFileRule;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 描述: 缓存资源
 *
 * @author colonel_zhou
 * 2020 年 下午2:05:44
 * @name:CacheResource
 */
public class CacheResource {


    private static final int CAPACITY = 32;

    private static final ConcurrentHashMap<String, Object> cacheMap = new ConcurrentHashMap<String, Object>(CAPACITY);

    private static final String IMG_RULE_KEY = "IMG_RULE_KEY";

    private static final String FILE_RULE_KEY = "FILE_RULE_KEY";

    /**
     * 获取文件上传规则数据
     *
     * @return
     */
    @SuppressWarnings("unchecked")
    public static List<SysFileRule> getFileRule() {
        Object object = cacheMap.get(FILE_RULE_KEY);
        List<SysFileRule> rules = null;
        if (object == null) {
            SysFileRuleMapper dao = AppUtil.getBean(SysFileRuleMapper.class);
            rules = dao.selectByMap(new HashMap<>());
            cacheMap.put(FILE_RULE_KEY, rules);
        } else {
            if (object instanceof List) {
                rules = (List<SysFileRule>) object;
            } else {
                rules = new ArrayList<SysFileRule>();
            }
        }
        return rules;
    }


    public static void clear() {
        cacheMap.clear();
    }
}
