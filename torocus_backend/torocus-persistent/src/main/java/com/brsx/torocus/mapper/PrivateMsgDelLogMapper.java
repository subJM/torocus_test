package com.brsx.torocus.mapper;

import com.brsx.torocus.model.PrivateMsgDelLog;
import java.util.List;
import java.util.Map;


/**
 * 个人消息删除记录表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-09-15 11:07:55
 */
public interface PrivateMsgDelLogMapper {


    /**
    * 根据ID获取单个数据
    */
    PrivateMsgDelLog selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<PrivateMsgDelLog> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(PrivateMsgDelLog privateMsgDelLog);

    /**
    * 更新
    * @return
    */
    int update(PrivateMsgDelLog privateMsgDelLog);

    PrivateMsgDelLog selectByObject(PrivateMsgDelLog privateMsgDelLog);
}
