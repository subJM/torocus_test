package com.brsx.torocus.service.impl;

import com.brsx.torocus.mapper.SysUserApplyMapper;
import com.brsx.torocus.mapper.SysUserMapper;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserApply;
import com.brsx.torocus.service.ISysUserApplyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("sysUserApplyService")
public class SysUserApplyServiceImpl implements ISysUserApplyService {

    @Resource
    private SysUserApplyMapper sysUserApplyMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    /**
     * 根据ID获取单个数据
     */
    public SysUserApply getById(String id) {
        return sysUserApplyMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return sysUserApplyMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<SysUserApply> getByMap(Map<String, Object> map) {
        return sysUserApplyMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(SysUserApply sysUserApply) {
        return sysUserApplyMapper.create(sysUserApply);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(SysUserApply sysUserApply) {
        return sysUserApplyMapper.update(sysUserApply);
    }

    @Override
    @Transactional
    public int updateUserStatus(String id, String userId, String status) {
        //待审核用户
        SysUserApply sysUserApply = sysUserApplyMapper.selectById(id);
        //上级代理
        SysUser sysUser = sysUserMapper.selectById(userId);
        sysUserApply.setAuditOperator(userId);
        sysUserApply.setAuditOperatorName(sysUser.getNickName());
        sysUserApply.setAuditTime(new Date());
        sysUserApply.setStatus(Integer.valueOf(status));
        sysUserApply.setGmtModified(new Date());
        int i = sysUserApplyMapper.update(sysUserApply);
        if (i > 0) {
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("id", sysUserApply.getSysUserId());
            SysUser modify = sysUserMapper.selectByMap(pMap).get(0);
            modify.setStatus(Integer.valueOf(status));
            modify.setModifyed(new Date());
            i = sysUserMapper.update(modify);
        }
        return i;
    }

    /**
     * 生成邀请码
     *
     * @return
     */
    public String generateInviteCode() {
        StringBuilder sb = new StringBuilder(5);
        SysUser sysUser = null;
        do {
            sb.delete(0, sb.length());
            for (int x = 0; x < 5; x++) {
                int i = (int) Math.round(Math.random() * 25);
                int j = (int) 'A' + i;
                char c = (char) j;
                sb.append(c);
            }
            sysUser = sysUserMapper.selectByInviteCode(sb.toString());
        } while (sysUser != null);
        return sb.toString();
    }
}