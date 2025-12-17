package com.brsx.torocus.mapper;

import com.brsx.torocus.model.OutToken;
import java.util.List;
import java.util.Map;


/**
 * 
 * 
 * @author A porter
 * @email A porter
 * @date 2020-10-22 10:17:08
 */
public interface OutTokenMapper {


    /**
    * 根据ID获取单个数据
    */
    OutToken selectById(Long id);

    /**
    * 根据ID获取单个数据
    */
    int delete(Long id);

    /**
    * 获取数据集合
    */
    List<OutToken> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(OutToken outToken);

    /**
    * 更新
    * @return
    */
    int update(OutToken outToken);

}
