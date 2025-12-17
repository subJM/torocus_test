package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserOrderSg;

import java.util.Map;


/**
 * 用户钱包表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserOrderSgMapper {

    int create(UserOrderSg userOrderSg);

    UserOrderSg selectByOrderId(Map<String,Object> map);
}
