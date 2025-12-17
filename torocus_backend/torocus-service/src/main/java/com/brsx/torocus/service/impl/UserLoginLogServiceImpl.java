package com.brsx.torocus.service.impl;

import com.brsx.torocus.dto.UserLoginLogDto;
import com.brsx.torocus.mapper.UserLoginLogMapper;
import com.brsx.torocus.model.UserLoginLog;
import com.brsx.torocus.service.UserLoginLogService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @ClassName: UserLoginLogServiceImpl
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 11:09
 * @Description:
 */
@Service("userLoginLogService")
public class UserLoginLogServiceImpl implements UserLoginLogService {
    @Resource
    private UserLoginLogMapper userLoginLogMapper;

    @Override
    public UserLoginLog getById(String id) {
        return userLoginLogMapper.getById(id);
    }

    @Override
    public int delete(String id) {
        return userLoginLogMapper.delete(id);
    }

    @Override
    public List<UserLoginLog> getByMap(Map<String, Object> map) {
        return userLoginLogMapper.getByMap(map);
    }

    @Override
    public List<UserLoginLogDto> getByPhone(List<Long> list) {
        return userLoginLogMapper.selectByPhone(list);
    }

    @Override
    public List<UserLoginLogDto> getByPh() {
        return userLoginLogMapper.selectByPh();
    }

    @Override
    public int create(UserLoginLog userLoginLog) {
        return userLoginLogMapper.create(userLoginLog);
    }

    @Override
    public int update(UserLoginLog userLoginLog) {
        return userLoginLogMapper.update(userLoginLog);
    }
}
