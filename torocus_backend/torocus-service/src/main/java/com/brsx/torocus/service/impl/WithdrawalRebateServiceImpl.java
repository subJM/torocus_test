package com.brsx.torocus.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.enums.RebateLogEnum;
import com.brsx.torocus.mapper.SysUserMapper;
import com.brsx.torocus.mapper.SysUserRebateLogMapper;
import com.brsx.torocus.mapper.UserMapper;
import com.brsx.torocus.mapper.WithdrawalTransactionMapper;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserRebateLog;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.WithdrawalTransaction;
import com.brsx.torocus.service.WithdrawalRebateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

@Service
public class WithdrawalRebateServiceImpl implements WithdrawalRebateService {

    private static final String KEY_ENABLED = "rebate.withdrawal.enabled";
    private static final String KEY_RATES = "rebate.withdrawal.rates";
    private static final String KEY_MIN_MARGIN = "rebate.withdrawal.minMargin";

    @Resource
    private WithdrawalTransactionMapper withdrawalTransactionMapper;
    @Resource
    private SysUserRebateLogMapper sysUserRebateLogMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private SysUserMapper sysUserMapper;

    @Override
    @Transactional
    public void distributeWithdrawalFeeRebate(Long withdrawalTxId) {
        WithdrawalTransaction tx = withdrawalTransactionMapper.selectById(withdrawalTxId);
        if (tx == null) {
            return;
        }

        // 설정 확인
        Object enabledObj = SysConfigCache.getVal(KEY_ENABLED);
        if (enabledObj == null || !"true".equalsIgnoreCase(String.valueOf(enabledObj))) {
            return;
        }
        Object ratesObj = SysConfigCache.getVal(KEY_RATES);
        if (ratesObj == null) {
            return;
        }
        JSONObject rates = JSONObject.parseObject(String.valueOf(ratesObj));
        int storeRate = rates.getIntValue("store");
        int distributorRate = rates.getIntValue("distributor");
        int hqRate = rates.getIntValue("hq");
        if (storeRate + distributorRate + hqRate != 100) {
            return;
        }

        // 트랜잭션/수수료 정보 확보 (여기서는 tx를 읽는 전용 쿼리가 필요하지만 생략)
        // charged fee는 tx.getFee(), network fee는 별도 컬럼이 없으므로 tx.getFee()가 청구 수수료라고 가정
        // 네트워크 수수료는 현재 구조상 별도 추적하지 않으므로 margin은 tx.getFee() 자체로 처리할 수 있음
        // 향후 networkFee 컬럼이 추가되면 margin = chargedFee - networkFee 로 교체

        // 가드: margin > 0
        BigDecimal margin = tx.getFee();
        if (margin == null || margin.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        Object minMarginObj = SysConfigCache.getVal(KEY_MIN_MARGIN);
        if (minMarginObj != null) {
            try {
                BigDecimal minMargin = new BigDecimal(String.valueOf(minMarginObj));
                if (margin.compareTo(minMargin) < 0) {
                    return;
                }
            } catch (Exception ignored) {}
        }

        // 경로 조회: 사용자 -> 매장(2급) -> 총판(1급) -> 본사(PL)
        User user = userMapper.selectById(String.valueOf(tx.getUserId()));
        if (user == null || user.getAgencyId() == null) {
            return;
        }
        SysUser agency = sysUserMapper.selectById(String.valueOf(user.getAgencyId())); // d2
        if (agency == null || agency.getAgencyId() == null) {
            return;
        }
        SysUser distributor = sysUserMapper.selectById(String.valueOf(agency.getAgencyId())); // d1

        // 분배 금액 계산
        BigDecimal storeAmt = margin.multiply(new BigDecimal(storeRate)).divide(new BigDecimal(100));
        BigDecimal distributorAmt = margin.multiply(new BigDecimal(distributorRate)).divide(new BigDecimal(100));
        BigDecimal hqAmt = margin.multiply(new BigDecimal(hqRate)).divide(new BigDecimal(100));

        Date now = new Date();
        // 매장(d2)
        insertRebateLog(user, agency.getId(), storeAmt, now, RebateLogEnum.TYPE_D2.code());
        // 총판(d1)
        insertRebateLog(user, distributor.getId(), distributorAmt, now, RebateLogEnum.TYPE_D1.code());
        // 본사(pl)
        insertRebateLog(user, -1L, hqAmt, now, RebateLogEnum.TYPE_PL.code());
    }

    private void insertRebateLog(User playerUser, Long rcId, BigDecimal amount, Date now, String type) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return;
        SysUserRebateLog log = new SysUserRebateLog();
        log.setBaseAmount(amount);
        log.setSUserId(playerUser.getAgencyId());
        log.setCUserId(playerUser.getId());
        log.setCUserPhone(String.valueOf(playerUser.getPhone()));
        log.setRcId(rcId);
        log.setGameId(-1L);
        log.setGameName("withdrawal");
        log.setGameSn("-1");
        log.setBillId(null);
        log.setGameFrom(RebateLogEnum.GAME_FROM_WITHDRAWAL.code());
        log.setGmtCreate(now);
        log.setGmtCreateYdmstr(com.brsx.torocus.common.util.DateUtils.getFromToString(now, "yyyy-MM-dd"));
        log.setGmtCreateYdstr(com.brsx.torocus.common.util.DateUtils.getFromToString(now, "yyyy-MM"));
        log.setGmtModified(now);
        log.setRcAmount(amount);
        log.setRebateRate(null);
        log.setRemarks("withdrawal fee rebate");
        log.setStatus(1);
        log.setTxstatus(0);
        log.setType(type);
        sysUserRebateLogMapper.create(log);
    }
}


