package com.brsx.torocus.service;


import com.brsx.torocus.model.Group;

import java.util.List;
import java.util.Map;

/**
 * 群表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IGroupService{

    /**
    * 根据ID获取单个数据
    */
    Group getById(Long id);

    /**
    * 根据ID删除单个数据
    */
    int delete(Long id);

    /**
    * 获取数据集合
    */
    List<Group> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(Group group);

    /**
    * 更新
    * @return
    */
    int update(Group group);

    /**
     * 群转让
     * @param groupId
     * @param uid
     * @return
     */
    int transfer(Long groupId, Long uid);

    int saveGroup(Group group, List<Long> memberIds);
}

