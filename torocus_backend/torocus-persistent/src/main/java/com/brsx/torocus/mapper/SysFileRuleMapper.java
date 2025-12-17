package com.brsx.torocus.mapper;

import com.brsx.torocus.model.SysFileRule;

import java.util.List;
import java.util.Map;

/**
 * @description: TODO 上传文件规则
 * @date: 2020/7/29 0029 11:42
 */
public interface SysFileRuleMapper {
    /**
     * 根据ID获取单个数据
     */
    SysFileRule selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<SysFileRule> selectByMap(Map<String,Object> map);

    /**
     * 新增
     * @return
     */
    int create(SysFileRule sysFileRule);

    /**
     * 更新
     * @return
     */
    int update(SysFileRule sysFileRule);
}
