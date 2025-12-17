package com.brsx.torocus.service;

import com.brsx.torocus.model.UserDeviceToken;

import java.util.List;

public interface IUserDeviceTokenService {
    int upsert(UserDeviceToken token);
    List<UserDeviceToken> getByUid(Long uid);
}


