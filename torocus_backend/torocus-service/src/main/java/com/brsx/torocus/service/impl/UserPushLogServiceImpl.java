package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.UserPushLogMapper;
import com.brsx.torocus.model.UserPushLog;
import com.brsx.torocus.service.IUserPushLogService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@Service("cUserPushLogService")
public class UserPushLogServiceImpl implements IUserPushLogService {

    @Resource
    private UserPushLogMapper userPushLogMapper;


    /**
     * 根据ID获取单个数据
     */
    public UserPushLog getById(Long id) {
        return userPushLogMapper.selectById(id.toString());
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(Long id) {
        return userPushLogMapper.delete(id.toString());
    }

    /**
     * 获取数据集合
     */
    public List<UserPushLog> getByMap(Map<String, Object> map) {
        return userPushLogMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(UserPushLog userPushLog) {
        return userPushLogMapper.create(userPushLog);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(UserPushLog userPushLog) {
        return userPushLogMapper.update(userPushLog);
    }

    @Override
    public List<UserPushLog> getByUidOrderByCreateTimeAsc(Long uid) {
        return userPushLogMapper.selectByUidOrderByCreateTimeAsc(uid);
    }

    @Override
    public int modifyBatch(List<Long> modifyList) {
        return userPushLogMapper.updateBatch(modifyList);
    }
}