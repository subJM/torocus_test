package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.SysNoticeMapper;
import com.brsx.torocus.model.SysNotice;
import com.brsx.torocus.service.ISysNoticeService;

@Service("sysNoticeService")
public class SysNoticeServiceImpl implements ISysNoticeService {

    @Resource
    private SysNoticeMapper sysNoticeMapper;



    /**
    * 根据ID获取单个数据
    */
    public SysNotice getById(String id){
        return sysNoticeMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return sysNoticeMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<SysNotice> getByMap(Map<String,Object> map){
        return sysNoticeMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(SysNotice sysNotice){
        return sysNoticeMapper.create(sysNotice);
    }

    /**
    * 更新
    * @return
    */
    public int update(SysNotice sysNotice){
        return sysNoticeMapper.update(sysNotice);
    }

    @Override
    public void updateNotice(String notice) {
        sysNoticeMapper.updateNotice(notice);
    }
}