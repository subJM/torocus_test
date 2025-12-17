package com.brsx.torocus.service;

import com.brsx.torocus.model.SysUserWithdrawLog;

import java.util.List;
import java.util.Map;

public interface ISysUserWithdrawLogService {


    List<SysUserWithdrawLog> getByMap(Map<String, Object> pMap);
}
