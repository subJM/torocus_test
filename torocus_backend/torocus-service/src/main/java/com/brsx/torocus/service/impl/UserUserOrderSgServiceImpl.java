package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.UserOrderSgMapper;
import com.brsx.torocus.model.UserOrderSg;
import com.brsx.torocus.service.IUserUserOrderSgService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

@Service("userUserOrderSgService")
public class UserUserOrderSgServiceImpl implements IUserUserOrderSgService {
    @Resource
    private UserOrderSgMapper userOrderSgMapper;

    @Override
    public int create(UserOrderSg userOrderSg) {
        return userOrderSgMapper.create(userOrderSg);
    }

    @Override
    public UserOrderSg getByOrderId(Map<String, Object> map) {
        return userOrderSgMapper.selectByOrderId(map);
    }
}