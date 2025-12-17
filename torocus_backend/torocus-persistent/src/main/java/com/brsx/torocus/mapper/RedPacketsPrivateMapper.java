package com.brsx.torocus.mapper;

import com.brsx.torocus.model.RedPacketsPrivate;
import com.brsx.torocus.model.RedPacketsPrivateRecord;

import java.util.List;
import java.util.Map;


/**
 * 好友红包
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface RedPacketsPrivateMapper {


    /**
    * 根据ID获取单个数据
    */
    RedPacketsPrivate selectById(String id);

    RedPacketsPrivate selectRedPacketsByChatLogId(Long id);
    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<RedPacketsPrivate> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(RedPacketsPrivate redPacketsPrivate);

    /**
    * 更新
    * @return
    */
    int update(RedPacketsPrivate redPacketsPrivate);

    List<RedPacketsPrivateRecord> getPrivateRecord(Map<String,Object> map);
}
