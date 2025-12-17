package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.model.UserFriend;

import java.util.List;
import java.util.Map;


/**
 * 用户好友表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserFriendMapper {


    /**
     * 根据ID获取单个数据
     */
    UserFriend selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);
    /**
     * 删除当前fid的所有关系
     */
    int deleteFri(String fid);
    /**
     * 获取数据集合
     */
    List<UserFriend> selectByMap(Map<String, Object> map);

    /**
     * 根据UID和fid查询好友
     */
    List<UserFriendDto> getByUidAndFid(Map<String, Object> map);

    /**
     * 根据昵称或者备注查询好友列表
     */
    List<UserFriendDto> getByNoteAndNickname(Map<String, Object> map);

    /**
     * 查询好友列表
     */
    List<UserFriendDto> getMoreById(String userId);

    /**
     * 查询是否为好友
     */
    UserFriendDto getByIdAndPhone(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserFriend userFriend);

    /**
     * 更新
     *
     * @return
     */
    int update(UserFriend userFriend);

    /**
     * 修改好友备注
     */
    int updateNoteByUidAndFid(UserFriend userFriend);

    /**
     * 保存好友申请
     */
    int insertFriendBatch(List<UserFriend> friendList);

    /**
     * 删除好友
     */
    int deleteFriendDoubleByMap(Map<String, Object> pMap);
}
