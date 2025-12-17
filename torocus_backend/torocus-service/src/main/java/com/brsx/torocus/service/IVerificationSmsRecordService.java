package com.brsx.torocus.service;


import com.brsx.torocus.model.VerificationSmsRecord;

import java.util.List;
import java.util.Map;

/**
 * 短信验证码记录表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 * @desc
 */
public interface IVerificationSmsRecordService{

    /**
    * 根据ID获取单个数据
    */
    VerificationSmsRecord getById(String id);

    /**
    * 根据ID删除单个数据
    */
    int delete(String id);

    /**
    * 获取数据集合
    */
    List<VerificationSmsRecord> getByMap(Map<String,Object> map);

    /**
    * 新增
    * @return
    */
    int create(VerificationSmsRecord verificationSmsRecord);

    /**
    * 更新
    * @return
    */
    int update(VerificationSmsRecord verificationSmsRecord);
}

