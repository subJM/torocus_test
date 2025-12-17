package com.brsx.torocus.mapper;

import com.brsx.torocus.dto.ExportWalletBittsLogDto;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletBittsLog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * 用户钱包比特币转账日志
 *
 * @author A porter
 * @email A porter
 * @date 2020-08-28 12:42:41
 */
public interface UserWalletBittsLogMapper {


    /**
     * 根据ID获取单个数据
     */
    UserWalletBittsLog selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<UserWalletBittsLog> selectByMap(Map<String, Object> map);

    /**
     * 后台获取数据集合
     */
    List<UserWalletBittsLog> selectByMapForAdmin(Map<String, Object> map);

    /**
     * 获取导出数据集合
     */
    List<ExportWalletBittsLogDto> selectExportWalletBittsLog(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(UserWalletBittsLog userWalletBittsLog);

    /**
     * 更新
     *
     * @return
     */
    int update(UserWalletBittsLog userWalletBittsLog);

    /**
     * 获取数据集合
     */
    List<UserWalletBittsLog> selectLogByMap(Map<String, Object> map);

    /**
     * 获取待归集的记录
     *
     * @param map
     * @return
     */
    List<UserWalletBittsLog> selecWaitGj(Map<String, Object> map);

    /**
     * 更新归集状态
     *
     * @param map
     * @return
     */
    int updateGjFinish(Map<String, Object> map);

    List<UserWallet> select1();

    BigDecimal select2(Long uid);

    /**
     * 根据姓名查询用户当天转账记录
     */
    List<UserWalletBittsLog> selectDayTransferLog(Map<String, Object> map);

    List<UserWalletBittsLog> selectListByMap(Map<String, Object> pMap);

    List<UserWalletBittsLog> selectSwapListByMap(Map<String, Object> pMap);

    BigDecimal selectPlatDataByMap(Map<String, Object> pMap);

}
