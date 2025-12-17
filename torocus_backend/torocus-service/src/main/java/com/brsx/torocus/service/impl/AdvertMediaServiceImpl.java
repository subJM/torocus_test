package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.AdvertMediaMapper;
import com.brsx.torocus.model.AdvertMedia;
import com.brsx.torocus.service.IAdvertMediaService;

@Service("advertMediaService")
public class AdvertMediaServiceImpl implements IAdvertMediaService {

    @Resource
    private AdvertMediaMapper advertMediaMapper;



    /**
    * 根据ID获取单个数据
    */
    public AdvertMedia getById(Long id){
        return advertMediaMapper.get(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(Long id){
        return advertMediaMapper.remove(id);
    }

    /**
     * 逻辑删
     *
     * @param id
     * @return
     */
    public int logicDelete(Long id){
        return advertMediaMapper.logicDelete(id);
    }

    /**
    * 获取数据集合
    */
    public List<AdvertMedia> getByMap(Map<String,Object> map){
        return advertMediaMapper.getByParams(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(AdvertMedia advertMedia){
        return advertMediaMapper.create(advertMedia);
    }

    /**
    * 更新
    * @return
    */
    public int update(AdvertMedia advertMedia){
        return advertMediaMapper.update(advertMedia);
    }
}