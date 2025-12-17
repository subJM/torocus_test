package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.UserGameDepositCfgMapper;
import com.brsx.torocus.model.UserGameDepositCfg;
import com.brsx.torocus.service.IUserGameDepositCfgService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: UserGameDepositCfgServiceImpl
 * @Author: yl
 * @CreateTime: 2021/4/27 0027 11:07
 * @Description: //TODO
 * @Version: 1.0
 */
@Service("userGameDepositCfgService")
public class UserGameDepositCfgServiceImpl implements IUserGameDepositCfgService {
    @Resource
    private UserGameDepositCfgMapper userGameDepositCfgMapper;

    @Override
    public UserGameDepositCfg getById(Long id) {
        return userGameDepositCfgMapper.selectById(id.toString());
    }

    @Override
    public List<UserGameDepositCfg> getByMap(Map<String, Object> map) {
        return userGameDepositCfgMapper.selectByMap(map);
    }

    @Override
    public int create(UserGameDepositCfg userGameDepositCfg) {
        return userGameDepositCfgMapper.create(userGameDepositCfg);
    }

    @Override
    public int update(UserGameDepositCfg userGameDepositCfg) {
        return userGameDepositCfgMapper.update(userGameDepositCfg);
    }

    @Override
    public int delete(Long id) {
        return userGameDepositCfgMapper.delete(id.toString());
    }
}
