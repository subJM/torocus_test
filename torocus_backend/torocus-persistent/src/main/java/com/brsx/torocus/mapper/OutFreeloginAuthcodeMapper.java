package com.brsx.torocus.mapper;

import com.brsx.torocus.model.OutFreeloginAuthcode;
import java.util.List;
import java.util.Map;


/**
 * 外部免密登录授权码表
 * 
 * @author A porter
 * @email A porter
 * @date 2020-12-30 12:12:07
 */
public interface OutFreeloginAuthcodeMapper {


    /**
    * 根据ID获取单个数据
    */
    OutFreeloginAuthcode selectById(Long id);

    /**
    * 根据ID获取单个数据
    */
    int delete(Long id);

    /**
    * 获取数据集合
    */
    List<OutFreeloginAuthcode> selectByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(OutFreeloginAuthcode outFreeloginAuthcode);

    /**
    * 更新
    * @return
    */
    int update(OutFreeloginAuthcode outFreeloginAuthcode);

}
