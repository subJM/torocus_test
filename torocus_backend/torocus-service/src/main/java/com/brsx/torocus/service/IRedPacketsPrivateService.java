package com.brsx.torocus.service;


import com.brsx.torocus.model.RedPacketsPrivate;
import com.brsx.torocus.model.RedPacketsPrivateRecord;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 好友红包
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IRedPacketsPrivateService{

    /**
    * 根据ID获取单个数据
    */
    RedPacketsPrivate getById(String id);

    RedPacketsPrivate getRedPacketsByChatLogId(Long id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<RedPacketsPrivate> getByMap(Map<String,Object> map);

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

    void savePrivateRedPackets(RedPacketsPrivate redPacketsPrivate, BigDecimal senderBalance);

    void receiveRedPackets(RedPacketsPrivate redPackets);

    void handleRedPacketById(String redPacketId);

    RedPacketsPrivate getRedPacketsById(Long redPacketsId);

    /**
     * 获取数据集合
     */
    List<RedPacketsPrivateRecord> getPrivateRecord(Map<String,Object> map);
}

