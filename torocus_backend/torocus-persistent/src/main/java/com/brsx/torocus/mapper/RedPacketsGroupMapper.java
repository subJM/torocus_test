package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.RedPacketsGroupDto;
import com.brsx.torocus.model.RedPacketsGroup;

import java.util.List;
import java.util.Map;


/**
 * 群红包
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface RedPacketsGroupMapper {


    /**
     * 根据ID获取单个数据
     */
    RedPacketsGroup selectById(String id);

    RedPacketsGroup selectRedPacketsByChatLogId(Long id);
    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<RedPacketsGroup> selectByMap(Map<String, Object> map);

    /**
     * 根据id、手机号、昵称查询红包列表
     */
    List<RedPacketsGroupDto> selectByIdAndNickName(Map<String, Object> map);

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

}
