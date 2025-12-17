package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.RedPacketsGroupDetailDto;
import org.springframework.stereotype.Service;

import java.util.Map;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;

import com.brsx.torocus.mapper.RedPacketsGroupDetailMapper;
import com.brsx.torocus.model.RedPacketsGroupDetail;
import com.brsx.torocus.service.IRedPacketsGroupDetailService;

@Service("redPacketsGroupDetailService")
public class RedPacketsGroupDetailServiceImpl implements IRedPacketsGroupDetailService {

    @Resource
    private RedPacketsGroupDetailMapper redPacketsGroupDetailMapper;


    /**
     * 根据ID获取单个数据
     */
    public RedPacketsGroupDetail getById(String id) {
        return redPacketsGroupDetailMapper.selectById(id);
    }

    @Override
    public RedPacketsGroupDetail getRedPacketsByChatLogId(Long id) {
        return redPacketsGroupDetailMapper.selectRedPacketsByChatLogId(id);
    }

    /**
     * 查询是否踩雷
     */
    @Override
    public List<RedPacketsGroupDetail> getByRedPacketsGroupId(Long id) {
        return redPacketsGroupDetailMapper.selectByRedPacketsId(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return redPacketsGroupDetailMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<RedPacketsGroupDetail> getByMap(Map<String, Object> map) {
        return redPacketsGroupDetailMapper.selectByMap(map);
    }

    @Override
    public List<Long> getRuidsByRedPacketId(Long rpId) {
        return redPacketsGroupDetailMapper.selectRuidsByRedPacketId(rpId);
    }

    @Override
    public List<RedPacketsGroupDetailDto> getByRedId(Long id) {
        return redPacketsGroupDetailMapper.selectByRedId(id);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(RedPacketsGroupDetail redPacketsGroupDetail) {
        return redPacketsGroupDetailMapper.create(redPacketsGroupDetail);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(RedPacketsGroupDetail redPacketsGroupDetail) {
        return redPacketsGroupDetailMapper.update(redPacketsGroupDetail);
    }

    @Override
    public List<RedPacketsGroupDetail> getDetailByRedPacketsId(Long redPacketsId) {
        return redPacketsGroupDetailMapper.selectDetailByRedPacketsId(redPacketsId);
    }
}