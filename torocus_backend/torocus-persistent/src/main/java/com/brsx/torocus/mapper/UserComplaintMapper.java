package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.UserComplaintDto;
import com.brsx.torocus.model.UserComplaint;
import com.brsx.torocus.model.UserComplaintData;

import java.util.List;
import java.util.Map;


/**
 * 用户投诉表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserComplaintMapper {


    /**
     * 根据ID获取单个数据
     */
    UserComplaint selectById(String id);

    /**
     * 根据ID获取
     */
    UserComplaintData selectUrlByUid(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserComplaint> selectByMap(Map<String, Object> map);

    /**
     * 根据用户id查询数据
     */
    List<UserComplaintDto> selectByUId(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserComplaint userComplaint);

    /**
     * 更新
     *
     * @return
     */
    int update(UserComplaint userComplaint);

}
