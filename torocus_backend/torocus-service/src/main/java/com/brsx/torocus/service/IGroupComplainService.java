package com.brsx.torocus.service;


import com.alibaba.fastjson.JSONObject;

import java.util.Map;
import java.util.List;
import com.brsx.torocus.model.GroupComplain;

/**
 * 群投诉
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-31 14:03:30
 * @desc
 */
public interface IGroupComplainService{

    /**
    * 根据ID获取单个数据
    */
    GroupComplain getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<GroupComplain> getByMap(Map<String, Object> map);

    /**
    * 新增
    * @return
    */
    int create(GroupComplain groupComplain);

    /**
    * 更新
    * @return
    */
    int update(GroupComplain groupComplain);
}

