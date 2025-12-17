package com.brsx.torocus.mapper;

import com.brsx.torocus.model.GroupComplain;
import java.util.List;
import java.util.Map;


/**
 * 群投诉
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-31 14:03:30
 */
public interface GroupComplainMapper {


    /**
    * 根据ID获取单个数据
    */
    GroupComplain selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<GroupComplain> selectByMap(Map<String, Object> map);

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
