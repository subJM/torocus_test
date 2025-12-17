package com.brsx.torocus.mapper;

import com.brsx.torocus.model.OutGame;
import java.util.List;
import java.util.Map;


/**
 * 外部游戏表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
public interface OutGameMapper {


    /**
    * 根据ID获取单个数据
    */
    OutGame selectById(Long id);

    /**
    * 根据ID获取单个数据
    */
    int delete(Long id);

    /**
    * 获取数据集合
    */
    List<OutGame> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(OutGame outGame);

    /**
    * 更新
    * @return
    */
    int update(OutGame outGame);

}
