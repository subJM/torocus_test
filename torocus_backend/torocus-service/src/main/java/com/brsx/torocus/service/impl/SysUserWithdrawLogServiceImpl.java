package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.SysUserWithdrawLogMapper;
import com.brsx.torocus.model.SysUserWithdrawLog;
import com.brsx.torocus.service.ISysUserWithdrawLogService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;


@Service
public class SysUserWithdrawLogServiceImpl implements ISysUserWithdrawLogService {

    @Resource
    private SysUserWithdrawLogMapper sysUserWithdrawLogMapper;

    @Override
    public List<SysUserWithdrawLog> getByMap(Map<String, Object> pMap) {
        return sysUserWithdrawLogMapper.selectByMap(pMap);
    }
}
