package com.brsx.torocus.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.alibaba.fastjson.JSONObject;
import javax.annotation.Resource;
import java.util.List;
import com.brsx.torocus.mapper.VerificationSmsRecordMapper;
import com.brsx.torocus.model.VerificationSmsRecord;
import com.brsx.torocus.service.IVerificationSmsRecordService;

@Service("verificationSmsRecordService")
public class VerificationSmsRecordServiceImpl implements IVerificationSmsRecordService {

    @Resource
    private VerificationSmsRecordMapper verificationSmsRecordMapper;



    /**
    * 根据ID获取单个数据
    */
    public VerificationSmsRecord getById(String id){
        return verificationSmsRecordMapper.selectById(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return verificationSmsRecordMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<VerificationSmsRecord> getByMap(Map<String,Object> map){
        return verificationSmsRecordMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(VerificationSmsRecord verificationSmsRecord){
        return verificationSmsRecordMapper.create(verificationSmsRecord);
    }

    /**
    * 更新
    * @return
    */
    public int update(VerificationSmsRecord verificationSmsRecord){
        return verificationSmsRecordMapper.update(verificationSmsRecord);
    }
}