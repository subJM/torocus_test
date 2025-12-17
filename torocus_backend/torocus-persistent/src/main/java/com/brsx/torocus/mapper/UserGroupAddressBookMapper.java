package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.UserGroupDto;
import com.brsx.torocus.model.UserGroupAddressBook;
import java.util.List;
import java.util.Map;


/**
 * 用户群通讯录
 * 
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserGroupAddressBookMapper {


    /**
    * 根据ID获取单个数据
    */
    UserGroupAddressBook selectById(String id);

    /**
    * 根据ID获取单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<UserGroupAddressBook> selectByMap(Map<String,Object> map);

    /**
     * 查询群聊列表
     */
    List<UserGroupDto> getGroupById(String userId);
    /**
    * 新增
    * @return
    */
    int create(UserGroupAddressBook userGroupAddressBook);

    /**
    * 更新
    * @return
    */
    int update(UserGroupAddressBook userGroupAddressBook);

}
