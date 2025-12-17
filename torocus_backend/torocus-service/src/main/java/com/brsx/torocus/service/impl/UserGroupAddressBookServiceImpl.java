package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.UserGroupDto;
import org.springframework.stereotype.Service;

import java.util.Map;

import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;
import java.util.List;

import com.brsx.torocus.mapper.UserGroupAddressBookMapper;
import com.brsx.torocus.model.UserGroupAddressBook;
import com.brsx.torocus.service.IUserGroupAddressBookService;

@Service("userGroupAddressBookService")
public class UserGroupAddressBookServiceImpl implements IUserGroupAddressBookService {

    @Resource
    private UserGroupAddressBookMapper userGroupAddressBookMapper;


    /**
     * 根据ID获取单个数据
     */
    public UserGroupAddressBook getById(String id) {
        return userGroupAddressBookMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return userGroupAddressBookMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<UserGroupAddressBook> getByMap(Map<String, Object> map) {
        return userGroupAddressBookMapper.selectByMap(map);
    }

    /**
     * 查询群聊列表
     */
    @Override
    public List<UserGroupDto> getGroupById(String userId) {
        return userGroupAddressBookMapper.getGroupById(userId);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(UserGroupAddressBook userGroupAddressBook) {
        return userGroupAddressBookMapper.create(userGroupAddressBook);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(UserGroupAddressBook userGroupAddressBook) {
        return userGroupAddressBookMapper.update(userGroupAddressBook);
    }
}