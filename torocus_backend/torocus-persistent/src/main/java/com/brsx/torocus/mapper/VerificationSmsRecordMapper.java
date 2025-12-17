package com.brsx.torocus.mapper;

import com.brsx.torocus.model.VerificationSmsRecord;

import java.util.List;
import java.util.Map;


/**
 * 短信验证码记录表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
public interface VerificationSmsRecordMapper {


    /**
     * 根据ID获取单个数据
     */
    VerificationSmsRecord selectById(String id);

    /**
     * 根据ID获取单个数据
     */
    int delete(String id);

    /**
     * 获取数据集合
     */
    List<VerificationSmsRecord> selectByMap(Map<String, Object> map);

    /**
     * 新增
     *
     * @return
     */
    int create(VerificationSmsRecord verificationSmsRecord);

    /**
     * 更新
     *
     * @return
     */
    int update(VerificationSmsRecord verificationSmsRecord);

    VerificationSmsRecord findLastRecord(VerificationSmsRecord param);
}
