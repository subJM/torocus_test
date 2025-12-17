package com.brsx.torocus.service;


import com.brsx.torocus.model.UserWalletBittsLog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface IUserWalletBittsLogService {


    List<UserWalletBittsLog> getListByMap(Map<String, Object> pMap);


    /**
     * 审批
     * @param logId
     * @param code 1=승인, 2=거절
     * @param adminId 관리자 ID (승인/거절한 관리자)
     * @return
     */
    Object handleTransfer(Long logId, Integer code, Long adminId);
    
    /**
     * 审批 (기존 호환성 유지, 관리자 ID 없이 호출 시)
     * @param logId
     * @param code
     * @return
     */
    Object handleTransfer(Long logId, Integer code);

    List<UserWalletBittsLog> getSwapListByMap(Map<String, Object> pMap);

    Map<String, BigDecimal> getPlatInAndOutData();

    UserWalletBittsLog getById(Long logId);

    int saveEntity(UserWalletBittsLog userWalletBittsLog);
}
