package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.SysUserLoginLogMapper;
import com.brsx.torocus.model.SysUserLoginLog;
import com.brsx.torocus.service.ISysUserLoginLogService;

@Service("sysUserLoginLogService")
public class SysUserLoginLogServiceImpl implements ISysUserLoginLogService {

    @Resource
    private SysUserLoginLogMapper sysUserLoginLogMapper;



    /**
    * 根据ID获取单个数据
    */
    public SysUserLoginLog getById(String id){
        return sysUserLoginLogMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return sysUserLoginLogMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<SysUserLoginLog> getByMap(Map<String,Object> map){
        return sysUserLoginLogMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(SysUserLoginLog sysUserLoginLog){
        return sysUserLoginLogMapper.create(sysUserLoginLog);
    }

    /**
    * 更新
    * @return
    */
    public int update(SysUserLoginLog sysUserLoginLog){
        return sysUserLoginLogMapper.update(sysUserLoginLog);
    }
}