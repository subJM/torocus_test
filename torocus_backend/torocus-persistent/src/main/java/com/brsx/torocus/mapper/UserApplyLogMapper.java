package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.FriendApplyLogDto;
import com.brsx.torocus.dto.GroupApplyLogDto;
import com.brsx.torocus.model.UserApplyLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;


/**
 * 用户申请记录
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserApplyLogMapper {


    /**
     * 根据ID获取单个数据
     */
    UserApplyLog selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserApplyLog> selectByMap(Map<String, Object> map);
    /**
     * 获取朋友申请记录列表
     */
    List<UserApplyLog> getFriendApplyForByMap(Map<String, Object> map);
    /**
     * 查询好友申请记录
     */
    List<FriendApplyLogDto> getApplyLog(String userId);

    /**
     * 新增
     *
     * @return
     */
    int create(UserApplyLog userApplyLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserApplyLog userApplyLog);


    /**
     * 获取群申请记录列表
     */
    List<GroupApplyLogDto> selectGroupApply(@Param("groupId") Long groupId, @Param("type") Integer type);

    /**
     * 待处理申请数量(好友)
     */
    int selectNeedHandleApplyNumByUserId(Map<String, Object> pMap);
}
