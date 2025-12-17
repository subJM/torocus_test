package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.SysConfigMapper;
import com.brsx.torocus.model.SysConfig;
import com.brsx.torocus.service.ISysConfigService;

@Service("sysConfigService")
public class SysConfigServiceImpl implements ISysConfigService {

    @Resource
    private SysConfigMapper sysConfigMapper;



    /**
    * 根据ID获取单个数据
    */
    public SysConfig getById(String id){
        return sysConfigMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return sysConfigMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<SysConfig> getByMap(Map<String,Object> map){
        return sysConfigMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(SysConfig sysConfig){
        return sysConfigMapper.create(sysConfig);
    }

    /**
    * 更新
    * @return
    */
    public int update(SysConfig sysConfig){
        return sysConfigMapper.update(sysConfig);
    }
}