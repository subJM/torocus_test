package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.UserDeviceTokenMapper;
import com.brsx.torocus.model.UserDeviceToken;
import com.brsx.torocus.service.IUserDeviceTokenService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service("userDeviceTokenService")
public class UserDeviceTokenServiceImpl implements IUserDeviceTokenService {

    @Resource
    private UserDeviceTokenMapper userDeviceTokenMapper;

    @Override
    public int upsert(UserDeviceToken token) {
        return userDeviceTokenMapper.upsert(token);
    }

    @Override
    public List<UserDeviceToken> getByUid(Long uid) {
        return userDeviceTokenMapper.selectByUid(uid);
    }
}


