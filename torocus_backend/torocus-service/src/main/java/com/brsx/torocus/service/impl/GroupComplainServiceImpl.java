package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.GroupComplainMapper;
import com.brsx.torocus.model.GroupComplain;
import com.brsx.torocus.service.IGroupComplainService;

@Service("groupComplainService")
public class GroupComplainServiceImpl implements IGroupComplainService {

    @Resource
    private GroupComplainMapper groupComplainMapper;



    /**
    * 根据ID获取单个数据
    */
    public GroupComplain getById(String id){
        return groupComplainMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return groupComplainMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<GroupComplain> getByMap(Map<String,Object> map){
        return groupComplainMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(GroupComplain groupComplain){
        return groupComplainMapper.create(groupComplain);
    }

    /**
    * 更新
    * @return
    */
    public int update(GroupComplain groupComplain){
        return groupComplainMapper.update(groupComplain);
    }
}