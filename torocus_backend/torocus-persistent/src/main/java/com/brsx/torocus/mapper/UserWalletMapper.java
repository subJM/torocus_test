package com.brsx.torocus.mapper;

import com.brsx.torocus.model.UserWallet;

import java.util.List;
import java.util.Map;


/**
 * 用户钱包表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface UserWalletMapper {


    /**
     * 根据ID获取单个数据
     */
    UserWallet selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserWallet> selectByMap(Map<String, Object> map);
    List<UserWallet> selectByMapTask(Map<String, Object> map);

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

    UserWallet selectUserWalletByUid(Long senderId);

    int updateByVrs(UserWallet modify);

    int updateBalanceByObj(UserWallet modifyStartUserWallet);

    /**
     * //TODO  查询系统内各币种数量总合
     *
     * @param
     * @return java.util.Map<java.lang.String, java.lang.Object>
     * @author yl
     * @date 2021/4/9 0009 10:29
     */
    Map<String, Object> selectWalletSum();

    /**
     * 归集手续费总和
     */
    Long selectGjkgf();
}
