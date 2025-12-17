package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserOutGameLog;

import java.util.List;
import java.util.Map;

public interface UserOutGameLogMapper {

    int create(UserOutGameLog userOutGameLog);

    List<UserOutGameLog> selectByUserId(Map<String,Object> map);
}
