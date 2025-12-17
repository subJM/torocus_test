package com.brsx.torocus.mapper;

import com.brsx.torocus.model.OutCallServerLog;
import java.util.List;
import java.util.Map;


/**
 * 外部服务调用日志
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
public interface OutCallServerLogMapper {


    /**
    * 根据ID获取单个数据
    */
    OutCallServerLog selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<OutCallServerLog> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(OutCallServerLog outCallServerLog);

    /**
    * 更新
    * @return
    */
    int update(OutCallServerLog outCallServerLog);

}
