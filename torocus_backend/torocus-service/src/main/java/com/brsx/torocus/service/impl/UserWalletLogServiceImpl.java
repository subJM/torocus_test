package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.UserWalletLogDto;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IUserWalletLogService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service("userWalletLogService")
public class UserWalletLogServiceImpl implements IUserWalletLogService {

    @Resource
    private UserWalletLogMapper userWalletLogMapper;


    /**
     * 根据ID获取单个数据
     */
    public UserWalletLog getById(String id) {
        return userWalletLogMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return userWalletLogMapper.delete(id);
    }

    @Override
    public int deleteByMap(Map<String, Object> map) {
        return userWalletLogMapper.deleteByMap(map);
    }

    /**
     * 获取数据集合
     */
    public List<UserWalletLog> getByMap(Map<String, Object> map) {
        return userWalletLogMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(UserWalletLog userWalletLog) {
        return userWalletLogMapper.create(userWalletLog);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(UserWalletLog userWalletLog) {
        return userWalletLogMapper.update(userWalletLog);
    }

    @Override
    public BigDecimal getTotalProceedsByUserId(Long userId) {
        return userWalletLogMapper.selectTotalProceedsByUserId(userId);
    }

    @Override
    public BigDecimal getTotalRebateAmountByMap(Map<String, Object> map) {
        return userWalletLogMapper.selectTotalRebateAmountByMap(map);
    }

    @Override
    public List<UserWalletLogDto> getSwapWalletLog(Map<String, Object> map) {
        return userWalletLogMapper.selectSwapWalletLog(map);
    }
}