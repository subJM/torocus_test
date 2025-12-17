package com.brsx.torocus.service;


import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.dto.OutGameOglBillDto;
import com.brsx.torocus.model.OutGameOglBill;

import java.util.List;
import java.util.Map;

/**
 * 外部游戏原始账单
 *
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 * @desc
 */
public interface IOutGameOglBillService {

    /**
     * 根据ID获取单个数据
     */
    OutGameOglBill getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<OutGameOglBill> getByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(OutGameOglBill outGameOglBill);

    /**
     * 更新
     *
     * @return
     */
    int update(OutGameOglBill outGameOglBill);

    /**
     * 接受赛事结果通知
     *
     * @param param
     * @return
     */
    Object acceptMatchNotice(JSONObject param);

    /**
     * 获取外部游戏记录
     */
    List<OutGameOglBillDto> getOutGame(Map<String, Object> map);
}

