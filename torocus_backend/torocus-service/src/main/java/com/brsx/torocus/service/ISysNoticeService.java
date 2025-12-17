package com.brsx.torocus.service;


import com.brsx.torocus.model.SysNotice;

import java.util.List;
import java.util.Map;

/**
 * 系统公告
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface ISysNoticeService{

    /**
    * 根据ID获取单个数据
    */
    SysNotice getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<SysNotice> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(SysNotice sysNotice);

    /**
    * 更新
    * @return
    */
    int update(SysNotice sysNotice);

    void updateNotice(String notice);
}

