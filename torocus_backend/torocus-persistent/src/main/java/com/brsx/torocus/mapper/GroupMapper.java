package com.brsx.torocus.mapper;

import com.brsx.torocus.model.Group;
import java.util.List;
import java.util.Map;


/**
 * 群表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface GroupMapper {


    /**
    * 根据ID获取单个数据
    */
    Group selectById(Long id);

    /**
    * 根据ID获取单个数据
    */
    int delete(Long id);

    /**
    * 获取数据集合
    */
    List<Group> selectByMap(Map<String,Object> map);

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

}
