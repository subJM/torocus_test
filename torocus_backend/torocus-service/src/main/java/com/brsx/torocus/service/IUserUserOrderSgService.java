package com.brsx.torocus.service;


import com.brsx.torocus.model.UserOrderSg;

import java.util.Map;

/**
 * 用户钱包表
 *
 * @author ranl
 * @email ranl
 * @date 2022-1-26 11:21:05
 * @desc
 */
public interface IUserUserOrderSgService {
    int create(UserOrderSg userOrderSg);
    UserOrderSg getByOrderId(Map<String, Object> map);
}

