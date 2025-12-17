package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.UserFriendDto;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;

import javax.annotation.Resource;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import com.brsx.torocus.mapper.UserFriendMapper;
import com.brsx.torocus.mapper.UserMapper;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserFriend;
import com.brsx.torocus.service.IUserFriendService;

@Service("userFriendService")
public class UserFriendServiceImpl implements IUserFriendService {

    @Resource
    private UserFriendMapper userFriendMapper;
    @Resource
    private UserMapper userMapper;


    /**
     * 根据ID获取单个数据
     */
    public UserFriend getById(String id) {
        return userFriendMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return userFriendMapper.delete(id);
    }

    @Override
    public int deleteFri(String fid) {
        return userFriendMapper.deleteFri(fid);
    }

    /**
     * 获取数据集合
     */
    public List<UserFriend> getByMap(Map<String, Object> map) {
        return userFriendMapper.selectByMap(map);
    }

    @Override
    public List<UserFriendDto> getByUidAndFid(Map<String, Object> map) {
        return userFriendMapper.getByUidAndFid(map);
    }

    @Override
    public List<UserFriendDto> getByNoteAndNickname(Map<String, Object> map) {
        return userFriendMapper.getByNoteAndNickname(map);
    }

    @Override
    public List<UserFriendDto> getMoreById(String userId) {
        return userFriendMapper.getMoreById(userId);
    }

    @Override
    public UserFriendDto getByIdAndPhone(Map<String, Object> map) {
        return userFriendMapper.getByIdAndPhone(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(UserFriend userFriend) {
        return userFriendMapper.create(userFriend);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(UserFriend userFriend) {
        return userFriendMapper.update(userFriend);
    }

    @Override
    public int updateNoteByUidAndFid(UserFriend userFriend) {
        return userFriendMapper.updateNoteByUidAndFid(userFriend);
    }

    @Override
    public int saveFriendRelationList(List<UserFriend> friendList) {
        return userFriendMapper.insertFriendBatch(friendList);
    }

    @Override
    public int deleteFriendDoubleByMap(Map<String, Object> pMap) {
        return userFriendMapper.deleteFriendDoubleByMap(pMap);
    }
    
    /**
	 * 手机通讯录匹配
	 */
	public Object phoneBookAddrMatch(JSONObject param) {
		String phones = param.getString("phones");
		Long uid = param.getLong("uid");
		String[] phs = phones.split(",");
		List<String> phoneList = Arrays.asList(phs);
		
		
		List<User> existUserList = userMapper.getByPhoneList(phoneList);
		
		Map<String, Object> paramMap  = new HashMap<String, Object>();
		paramMap.put("uid", uid);
		
		List<UserFriend> friendsList = userFriendMapper.selectByMap(paramMap);
		
		
		JSONArray resultList = new JSONArray();
		
		for (String phone : phoneList) {
			JSONObject phoneInfo = new JSONObject();
			
			boolean isExists = false;
			boolean isFriends = false;
			phoneInfo.put("phone", phone);
			
			for (User extUser : existUserList) {
				if (phone.equals(extUser.getPhone().toString())) {
					
					JSONObject existsInfo = new JSONObject();
					existsInfo.put("id", extUser.getId());
					existsInfo.put("nickName", extUser.getNickName());
					existsInfo.put("headimgurl", extUser.getHeadimgurl());
					phoneInfo.put("existsInfo", existsInfo);
					
					isExists = true;
					break;
				}
			}
			
			if (isExists) {
				JSONObject existsInfo = phoneInfo.getJSONObject("existsInfo");
				Long extUid = existsInfo.getLong("id");
				for (UserFriend friend : friendsList) {
					if (friend.getFid().equals(extUid)) {
						
						
						JSONObject friendInfo = new JSONObject();
						friendInfo.put("note", friend.getNote());
						friendInfo.put("created", friend.getCreated());
						phoneInfo.put("friendInfo", friendInfo);
						
						isFriends = true;
						break;
					}
				}
			}
			
			phoneInfo.put("isExists", isExists);
			phoneInfo.put("isFriends", isFriends);
			
			resultList.add(phoneInfo);
		}
		
		//剔除没有注册的手机
		Iterator<Object> iterator = resultList.iterator();
		while (iterator.hasNext()) {
			JSONObject rsObj = (JSONObject) iterator.next();
			String phone = rsObj.getString("phone");
			boolean isRegist = false;
			for (User user : existUserList) {
				if (phone.equals(user.getPhone().toString())) {
					isRegist = true;
					break;
				}
			}
			if (!isRegist) {
				iterator.remove();
			}
		}
		
		return MsgUtil.success(resultList);
	}
}