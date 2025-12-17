package com.brsx.torocus.service;


import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.dto.ExportWalletBittsLogDto;
import com.brsx.torocus.model.ComputeInfo;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletBittsLog;
import com.brsx.torocus.model.UserWalletNts;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * 用户钱包表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IUserWalletService {

    /**
     * 根据ID获取单个数据
     */
    UserWallet getById(String id);

    /**
     * 根据ID删除单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserWallet> getByMap(Map<String, Object> map);

    List<UserWallet> getByMapTask(Map<String, Object> map);
    /**
     * 获取数据集合
     */
    List<UserWalletBittsLog> selectWalletBittsLogByMap(Map<String, Object> map);

    /**
     * 获取导出数据集合
     */
    List<ExportWalletBittsLogDto> selectExportWalletBittsLog(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserWallet userWallet);

    /**
     * 更新
     *
     * @return
     */
    int update(UserWallet userWallet);

    UserWallet getUserWalletByUid(Long senderId);

    /**
     * 初始化
     *
     * @param uid
     * @return
     */
    Object initWalletByUid(Long uid);

    /**
     * 查询钱包信息
     *
     * @param uid
     * @return
     */
    Object info(Long uid);

    /**
     * 比特币转换
     *
     * @param param
     * @return
     */
    Object bitTransfer(JSONObject param);

    /**
     * 比特币通知
     *
     * @param msg
     * @return
     */
    Object bitNoticeNew(String msg);

    /**
     * 定时器自动归集
     *
     * @return
     */
    Object autoguiji(String bitName);

    /**
     * bit币变更记录
     *
     * @param param
     * @return
     */
    Object bitLog(JSONObject param);

    List<ComputeInfo> compute();

    int changeTorocusToGameAmount(Long userId, BigDecimal amountDecimal);

    int changeGameAmountToTorocus(Long userId, BigDecimal amountDecimal);

    Object swapWalletAmountByType(Long userId, BigDecimal amount, int type);

    /**
     * 发起提现
     *
     * @param sysUserId
     * @param appUserId
     * @param amount
     * @return
     */
    Object startWithdrawCash(Long sysUserId, Long appUserId, String amount);

    /**
     * //TODO  查询系统内各币种数量总合
     *
     * @param
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author yl
     * @date 2021/4/9 0009 10:29
     */
    Map<String, Object> getWalletSum();


    /**
     * 查询ID小于 id的所有钱包数据 U盾 批量修改地址专用
     * @param id
     * @return
     */
    List<UserWalletNts> selectUserWaltforIdfw(String date);

    /**
     * U盾 批量修改地址专用
     * @param userWallet
     */
    void updatefiltrcusdtAddr(UserWalletNts userWallet);

    /**
     * 根据地址查询 钱包信息
     * @param userWallet
     * @return
     */
    UserWalletNts selectByAddr(UserWalletNts userWallet);//

    /**
     * 根据usdt_trc20地址 修改usdt_trc20钱包金额
     * @param userWallet
     */
    void updateusdtrc20price(UserWalletNts userWallet);//根据 TorocusTrc20地址 修改TorocusTrc20钱包金额

    /**
     * 根据BSC扫块结果更新钱包余额
     * @param hash
     * @param from
     * @param to
     * @param amount
     */
    void updateBscWallet(String hash, String from, String to, BigDecimal amount, BigInteger blockNumber);

    void updateTrcWallet(String hash, String from, String to, BigDecimal amount, BigInteger blockNumber);

    /**
     * 获取初始化的区块高度
     * @return
     */
    BigInteger bscBlockNumber();
}

