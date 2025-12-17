package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.UserComplaintDto;
import com.brsx.torocus.model.UserComplaintData;
import org.springframework.stereotype.Service;

import java.util.Map;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;

import com.brsx.torocus.mapper.UserComplaintMapper;
import com.brsx.torocus.model.UserComplaint;
import com.brsx.torocus.service.IUserComplaintService;

@Service("userComplaintService")
public class UserComplaintServiceImpl implements IUserComplaintService {

    @Resource
    private UserComplaintMapper userComplaintMapper;


    /**
     * 根据ID获取单个数据
     */
    public UserComplaint getById(String id) {
        return userComplaintMapper.selectById(id);
    }

    @Override
    public UserComplaintData getUrlByUid(String id) {
        return userComplaintMapper.selectUrlByUid(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return userComplaintMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<UserComplaint> getByMap(Map<String, Object> map) {
        return userComplaintMapper.selectByMap(map);
    }

    @Override
    public List<UserComplaintDto> getByUId(Map<String, Object> map) {
        return userComplaintMapper.selectByUId(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(UserComplaint userComplaint) {
        return userComplaintMapper.create(userComplaint);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(UserComplaint userComplaint) {
        return userComplaintMapper.update(userComplaint);
    }
}