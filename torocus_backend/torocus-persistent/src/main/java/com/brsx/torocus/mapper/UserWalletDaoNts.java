package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserWalletNts;

import java.util.List;

public interface UserWalletDaoNts {


    /**
     * jiaobengg
     * @param id
     * @return
     */
    List<UserWalletNts> selectByUserForId(String date);
    void updatefiltrcusdtAddr(UserWalletNts userWallet);


    /**
     * 回调
     */
    UserWalletNts selectByAddr(UserWalletNts userWallet);//根据地址查询 钱包信息
    void updateusdtrc20price(UserWalletNts userWallet);//根据usdt_trc20地址 修改usdt_trc20钱包金额
}