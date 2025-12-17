package com.brsx.torocus.mapper;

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
 */
public interface RedPacketsGroupDetailMapper {


    /**
     * 根据ID获取单个数据
     */
    RedPacketsGroupDetail selectById(String id);

    RedPacketsGroupDetail selectRedPacketsByChatLogId(Long id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<RedPacketsGroupDetail> selectByMap(Map<String, Object> map);

    List<Long> selectRuidsByRedPacketId(Long rpId);
    /**
     * 查询红包领取详情
     */
    List<RedPacketsGroupDetailDto> selectByRedId(Long id);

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

    /**
     * 查询是否踩雷列表
     */
    List<RedPacketsGroupDetail> selectByRedPacketsId(Long redPacketsId);

    void updateBatch(List<RedPacketsGroupDetail> redPacketsGroupDetailBatch);

    List<RedPacketsGroupDetail> selectDetailByRedPacketsId(Long redPacketsId);
}
