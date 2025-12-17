package com.brsx.torocus.service;


import com.brsx.torocus.dto.RedPacketsGroupDto;
import com.brsx.torocus.model.RedPacketsGroup;
import com.brsx.torocus.model.User;

import java.util.List;
import java.util.Map;

/**
 * 群红包
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IRedPacketsGroupService {

    /**
     * 根据ID获取单个数据
     */
    RedPacketsGroup getById(String id);

    RedPacketsGroup getRedPacketsByChatLogId(Long id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<RedPacketsGroup> getByMap(Map<String, Object> map);

    /**
     * 根据id、手机号、昵称查询红包列表
     */
    List<RedPacketsGroupDto> getByIdAndNickName(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(RedPacketsGroup redPacketsGroup);

    /**
     * 更新
     *
     * @return
     */
    int update(RedPacketsGroup redPacketsGroup);

    int receiveGroupRedPackets(Long userId, RedPacketsGroup redPacketsGroup);

    void handleRedPacketById(String redPacketId);

    RedPacketsGroup getRedPacketsById(Long redPacketsId);
}

