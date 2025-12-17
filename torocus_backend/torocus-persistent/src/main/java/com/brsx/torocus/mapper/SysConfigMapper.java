package com.brsx.torocus.mapper;

import com.brsx.torocus.model.SysConfig;
import java.util.List;
import java.util.Map;


/**
 * 系统配置表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface SysConfigMapper {


    /**
    * 根据ID获取单个数据
    */
    SysConfig selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<SysConfig> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(SysConfig sysConfig);

    /**
    * 更新
    * @return
    */
    int update(SysConfig sysConfig);

}
