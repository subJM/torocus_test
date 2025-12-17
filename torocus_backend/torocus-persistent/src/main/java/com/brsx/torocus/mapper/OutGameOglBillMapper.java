package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.OutGameOglBillDto;
import com.brsx.torocus.dto.UserGameDto;
import com.brsx.torocus.model.OutGameOglBill;

import java.util.List;
import java.util.Map;


/**
 * 外部游戏原始账单
 *
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
public interface OutGameOglBillMapper {


    /**
     * 根据ID获取单个数据
     */
    OutGameOglBill selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<OutGameOglBill> selectByMap(Map<String, Object> map);
    
    /**
     * 获取统计数量
     */
    int selectUserCountByMap(Map<String, Object> map);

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
     * 外部游戏记录
     */
    List<UserGameDto> selectAll();

    /**
     * 通过id游戏记录
     */
    List<UserGameDto> selectByUidList(Map<String, Object> pMap);

    /**
     * 获取外部游戏记录
     */
    List<OutGameOglBillDto> selectOutGame(Map<String, Object> map);
}
