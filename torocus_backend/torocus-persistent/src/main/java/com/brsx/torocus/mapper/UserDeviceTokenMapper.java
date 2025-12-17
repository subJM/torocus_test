package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserDeviceToken;
import java.util.List;

public interface UserDeviceTokenMapper {
    int upsert(UserDeviceToken token);
    List<UserDeviceToken> selectByUid(Long uid);
}


