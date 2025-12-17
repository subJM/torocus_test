package com.brsx.torocus.mapper;

import java.util.List;
import java.util.Map;

import com.brsx.torocus.model.CommOperateLog;


/**
 * 通用操作日志
 *
 * @author yl
 * @email 1576492213@qq.com
 * @date 2021-01-05 17:28:04
 */
public interface CommOperateLogMapper {


    /**
     * 根据ID获取单个数据
     */
    CommOperateLog selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<CommOperateLog> selectByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(CommOperateLog commOperateLog);

    /**
     * 更新
     *
     * @return
     */
    int update(CommOperateLog commOperateLog);

    
}
