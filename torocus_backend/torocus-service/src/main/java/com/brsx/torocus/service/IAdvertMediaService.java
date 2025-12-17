package com.brsx.torocus.service;


import com.alibaba.fastjson.JSONObject;

import java.util.Map;
import java.util.List;
import com.brsx.torocus.model.AdvertMedia;

/**
 * 广告媒体表
 *
 * @author A porter
 * @email A porter
 * @date 2020-09-28 16:25:38
 * @desc
 */
public interface IAdvertMediaService{

    /**
    * 根据ID获取单个数据
    */
    AdvertMedia getById(Long id);

    /**
    * 根据ID删除单个数据
    */
    int delete(Long id);

    /**
     * 逻辑删
     *
     * @param id
     * @return
     */
    int logicDelete(Long id);

    /**
    * 获取数据集合
    */
    List<AdvertMedia> getByMap(Map<String, Object> map);

    /**
    * 新增
    * @return
    */
    int create(AdvertMedia advertMedia);

    /**
    * 更新
    * @return
    */
    int update(AdvertMedia advertMedia);
}

