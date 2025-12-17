package com.brsx.torocus.service;


import com.brsx.torocus.dto.RedPacketsGroupDetailDto;
import com.brsx.torocus.model.RedPacketsGroupDetail;

import java.util.List;
import java.util.Map;

/**
 * 群红包明细
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IRedPacketsGroupDetailService {

    /**
     * 根据ID获取单个数据
     */
    RedPacketsGroupDetail getById(String id);

    RedPacketsGroupDetail getRedPacketsByChatLogId(Long id);

    /**
     * 查询是否踩雷
     */
    List<RedPacketsGroupDetail> getByRedPacketsGroupId(Long id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<RedPacketsGroupDetail> getByMap(Map<String, Object> map);
    List<Long> getRuidsByRedPacketId(Long rpId);
    /**
     * 查询红包领取详情
     */
    List<RedPacketsGroupDetailDto> getByRedId(Long id);

    /**
     * 新增
     *
     * @return
     */
    int create(RedPacketsGroupDetail redPacketsGroupDetail);

    /**
     * 更新
     *
     * @return
     */
    int update(RedPacketsGroupDetail redPacketsGroupDetail);

    List<RedPacketsGroupDetail> getDetailByRedPacketsId(Long redPacketsId);
}

