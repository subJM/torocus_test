package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.enums.WalletLogType;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.mapper.UserMapper;
import com.brsx.torocus.mapper.UserWalletBittsLogMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.mapper.WithdrawalTransactionMapper;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletBittsLog;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.model.WithdrawalTransaction;
import com.brsx.torocus.service.IHotWalletService;
import org.apache.commons.lang3.StringUtils;
import com.brsx.torocus.service.IUserWalletBittsLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
public class UserWalletBittsLogServiceImpl implements IUserWalletBittsLogService {

    private Logger logger = LoggerFactory.getLogger(UserWalletBittsLogServiceImpl.class);

    @Resource
    private UserWalletBittsLogMapper userWalletBittsLogMapper;

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;

    @Resource
    private WithdrawalTransactionMapper withdrawalTransactionMapper;

    @Resource
    private IHotWalletService hotWalletService;

    private static Object obj = new Object();

    @Override
    public List<UserWalletBittsLog> getListByMap(Map<String, Object> pMap) {
        return userWalletBittsLogMapper.selectListByMap(pMap);
    }

    /**
     * 审批
     *
     * @param logId
     * @param code
     * @return
     */
    @Transactional
    public Object handleTransferOld(Long logId, Integer code) {
        synchronized (obj) {
            UserWalletBittsLog userWalletBittsLog = userWalletBittsLogMapper.selectById(logId.toString());
            if (!userWalletBittsLog.getStatus().contains(BitCoinConstant.STATUS_WAITSH)) {
                return MsgUtil.failure("已处理");
            }
            Long fromUid = userWalletBittsLog.getFromUid();
            String bitName = userWalletBittsLog.getBitName();
            BigDecimal applyAmount = userWalletBittsLog.getBitAmount();
            UserWalletBittsLog modifyLog = new UserWalletBittsLog();
            modifyLog.setId(logId);
            modifyLog.setModifyed(new Date());
            if (code == 1) {
                ResultMsg approvalResult = approveWithdrawal(userWalletBittsLog, modifyLog, null); // 기존 메서드 호환성
                if (!approvalResult.isOk()) {
                    return approvalResult;
                }
            } else {
                rejectWithdrawal(userWalletBittsLog, null); // 기존 메서드 호환성
                returnAmount(fromUid, bitName, applyAmount);
                modifyLog.setStatus(BitCoinConstant.STATUS_REJECT);
            }
            userWalletBittsLogMapper.update(modifyLog);
            return MsgUtil.success();
        }
    }
    @Override
    @Transactional
    public Object handleTransfer(Long logId, Integer code) {
        // 관리자 ID 없이 호출 시 null로 처리 (기존 호환성)
        return handleTransfer(logId, code, null);
    }
    
    @Override
    @Transactional
    public Object handleTransfer(Long logId, Integer code, Long adminId) {
        synchronized (obj) {
            UserWalletBittsLog userWalletBittsLog = userWalletBittsLogMapper.selectById(logId.toString());
            if (!userWalletBittsLog.getStatus().contains(BitCoinConstant.STATUS_WAITSH)) {
                return MsgUtil.failure("已处理");
            }
            Long fromUid = userWalletBittsLog.getFromUid();
            String bitName = userWalletBittsLog.getBitName();
            BigDecimal applyAmount = userWalletBittsLog.getBitAmount();
            UserWalletBittsLog modifyLog = new UserWalletBittsLog();
            modifyLog.setId(logId);
            modifyLog.setModifyed(new Date());
            ResultMsg result;
            if (code == 1) {
                result = approveWithdrawal(userWalletBittsLog, modifyLog, adminId);
                if (!result.isOk()) {
                    return result;
                }
            } else {
                // 거절 시 관리자 정보 기록
                rejectWithdrawal(userWalletBittsLog, adminId);
                returnAmount(fromUid, bitName, applyAmount);
                modifyLog.setStatus(BitCoinConstant.STATUS_REJECT);
                result = MsgUtil.success();
            }
            userWalletBittsLogMapper.update(modifyLog);
            return result;
        }
    }

    @Override
    public List<UserWalletBittsLog> getSwapListByMap(Map<String, Object> pMap) {
        return userWalletBittsLogMapper.selectSwapListByMap(pMap);
    }

    @Override
    public Map<String, BigDecimal> getPlatInAndOutData() {
        String today = DateUtils.toString(new Date(), "yyyy-MM-dd");
        Map<String, Object> pMap = new HashMap<>();
        pMap.put("status", BitCoinConstant.STATUS_SUCCESS);
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        //*****************************************************************USDT_TRC20*****************************************************************
        pMap.put("bitName", BitCoinConstant.BIT_TOROCUS_TRC20);
        pMap.put("inoutType", BitCoinConstant.OP_IN);
        //平台USDT总转入值
        BigDecimal usdtInAmountTotal = userWalletBittsLogMapper.selectPlatDataByMap(pMap);
        //平台USDT今日转入值
        pMap.put("todayStr", today);
        BigDecimal usdtInAmountToday = userWalletBittsLogMapper.selectPlatDataByMap(pMap);
        //平台USDT今日转出值
        pMap.put("inoutType", BitCoinConstant.OP_OUT);
        BigDecimal usdtOutAmountToday = userWalletBittsLogMapper.selectPlatDataByMap(pMap);
        //平台USDT总转出值
        pMap.remove("todayStr");
        BigDecimal usdtOutAmountTotal = userWalletBittsLogMapper.selectPlatDataByMap(pMap);
        
        // 4개 코인만 지원하므로 FIL 관련 통계 제거
        // FIL은 지원하지 않는 코인이므로 0으로 반환
        BigDecimal filOutAmountTotal = BigDecimal.ZERO;
        BigDecimal filOutAmountToday = BigDecimal.ZERO;
        BigDecimal filInAmountToday = BigDecimal.ZERO;
        BigDecimal filInAmountTotal = BigDecimal.ZERO;

        HashMap<String, BigDecimal> rMap = new HashMap<>();
        rMap.put("usdtInAmountTotal", usdtInAmountTotal);
        rMap.put("usdtInAmountToday", usdtInAmountToday);
        rMap.put("usdtOutAmountToday", usdtOutAmountToday);
        rMap.put("usdtOutAmountTotal", usdtOutAmountTotal);
        rMap.put("filOutAmountTotal", filOutAmountTotal);
        rMap.put("filOutAmountToday", filOutAmountToday);
        rMap.put("filInAmountToday", filInAmountToday);
        rMap.put("filInAmountTotal", filInAmountTotal);
        return rMap;
    }

    @Override
    public UserWalletBittsLog getById(Long logId) {
        return userWalletBittsLogMapper.selectById(logId.toString());
    }

    @Override
    public int saveEntity(UserWalletBittsLog userWalletBittsLog) {
        return userWalletBittsLogMapper.create(userWalletBittsLog);
    }

    private ResultMsg approveWithdrawal(UserWalletBittsLog userWalletBittsLog, UserWalletBittsLog modifyLog, Long adminId) {
        if (hotWalletService == null) {
            return MsgUtil.failure("Hot Wallet 서비스가 설정되지 않았습니다.");
        }
        String mappedCoin = resolveHotWalletCoin(userWalletBittsLog.getBitName());
        if (StringUtils.isBlank(mappedCoin)) {
            return MsgUtil.failure("지원하지 않는 코인입니다.");
        }
        String fromAddress = hotWalletService.getHotWalletAddress(mappedCoin);
        if (StringUtils.isBlank(fromAddress)) {
            return MsgUtil.failure("Hot Wallet 주소가 설정되지 않았습니다.");
        }

        WithdrawalTransaction transaction = new WithdrawalTransaction();
        transaction.setUserId(userWalletBittsLog.getFromUid());
        transaction.setCoinType(userWalletBittsLog.getBitName());
        transaction.setAmount(userWalletBittsLog.getBitAmount());
        BigDecimal fee = userWalletBittsLog.getServiceAmount() == null ? BigDecimal.ZERO : userWalletBittsLog.getServiceAmount();
        transaction.setFee(fee);
        transaction.setNetAmount(userWalletBittsLog.getBitAmount().subtract(fee));
        transaction.setFromAddress(fromAddress);
        transaction.setToAddress(userWalletBittsLog.getToAddr());
        transaction.setStatus("pending");
        transaction.setConfirmations(0);
        transaction.setRequiredConfirmations(getRequiredConfirmations(mappedCoin));
        transaction.setCreatedAt(new Date());
        
        // 관리자 승인 정보 기록
        if (adminId != null && adminId > 0) {
            transaction.setAdminApprovedBy(adminId);
            transaction.setApprovedAt(new Date());
        }
        
        withdrawalTransactionMapper.insert(transaction);

        modifyLog.setStatus(BitCoinConstant.STATUS_PROCESS);
        modifyLog.setRemark("withdrawal_tx:" + transaction.getId());

        logger.info("출금 승인 요청 생성 - logId: {}, txId: {}, coin: {}, adminId: {}", 
            userWalletBittsLog.getId(), transaction.getId(), userWalletBittsLog.getBitName(), adminId);
        return MsgUtil.success("출금 요청이 Hot Wallet 처리 대기열에 추가되었습니다.");
    }
    
    /**
     * 출금 거절 처리 (관리자 정보 기록)
     */
    private void rejectWithdrawal(UserWalletBittsLog userWalletBittsLog, Long adminId) {
        // UserWalletBittsLog의 remark에서 withdrawal_tx ID를 찾아서 업데이트
        String remark = userWalletBittsLog.getRemark();
        if (StringUtils.isNotBlank(remark) && remark.startsWith("withdrawal_tx:")) {
            try {
                Long txId = Long.parseLong(remark.substring("withdrawal_tx:".length()).trim());
                WithdrawalTransaction transaction = withdrawalTransactionMapper.selectById(txId);
                if (transaction != null && "pending".equals(transaction.getStatus())) {
                    transaction.setRejectedBy(adminId);
                    transaction.setRejectedAt(new Date());
                    transaction.setRejectionReason("관리자에 의해 거절됨");
                    transaction.setStatus("failed");
                    withdrawalTransactionMapper.updateByPrimaryKey(transaction);
                    logger.info("출금 거절 처리 - txId: {}, adminId: {}", txId, adminId);
                }
            } catch (Exception e) {
                logger.warn("출금 거절 정보 업데이트 실패 - remark: {}, error: {}", remark, e.getMessage());
            }
        }
    }

    private String resolveHotWalletCoin(String bitName) {
        if (bitName == null) {
            return null;
        }
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        switch (bitName) {
            case BitCoinConstant.BIT_TOROCUS_TRC20:
            case "USDT_TRC20":
                return BitCoinConstant.BIT_TRX; // USDT_TRC20 uses TRX Hot Wallet
            case BitCoinConstant.BIT_TOROCUS_BSC20:
            case "CNM":
                return BitCoinConstant.BIT_BSC; // CNM uses BNB Hot Wallet
            case BitCoinConstant.BIT_BSC:
            case "BNB":
                return BitCoinConstant.BIT_BSC; // BNB uses BNB Hot Wallet
            case BitCoinConstant.BIT_TRX: // BIT_TRX = "TRX"
                return BitCoinConstant.BIT_TRX; // TRX uses TRX Hot Wallet
            default:
                logger.warn("지원하지 않는 코인 타입: {}", bitName);
                return null;
        }
    }

    private int getRequiredConfirmations(String coin) {
        if (coin == null) {
            return 12;
        }
        switch (coin.toUpperCase()) {
            case "BTC":
                return 3;
            case "ETH":
            case "BNB":
                return 12;
            case "TRX":
                return 20;
            default:
                return 12;
        }
    }


    /**
     * 退回金额
     *
     * @param fromUid
     * @param bitName
     * @param applyAmount
     */
    public void returnAmount(Long fromUid, String bitName, BigDecimal applyAmount) {
        BigDecimal balance = BigDecimal.ZERO;
        UserWallet userWallet = userWalletMapper.selectUserWalletByUid(fromUid);
        UserWallet modify = new UserWallet();
        modify.setId(userWallet.getId());
        // 4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB
        if (bitName.equals(BitCoinConstant.BIT_TOROCUS_TRC20) || bitName.equals("USDT_TRC20")) {
            balance = userWallet.getBitTorocusTrc20().add(applyAmount);
            modify.setBitTorocusTrc20(balance);
        } else if (bitName.equals(BitCoinConstant.BIT_BSC) || bitName.equals("BNB")) {
            balance = userWallet.getBitBnb().add(applyAmount);
            modify.setBitBnb(balance);
        } else if (bitName.equals(BitCoinConstant.BIT_TRX) || bitName.equals("TRX")) {
            balance = userWallet.getBitTrx().add(applyAmount);
            modify.setBitTrx(balance);
        } else if (bitName.equals(BitCoinConstant.BIT_CNM) || bitName.equals("CNM")) {
            balance = userWallet.getBitCnm().add(applyAmount);
            modify.setBitCnm(balance);
        } else {
            logger.warn("지원하지 않는 코인 타입에 대한 금액 반환 요청: {}", bitName);
            return;
        }
        modify.setVersion(userWallet.getVersion());
        modify.setModified(new Date());
        int isOk = userWalletMapper.updateBalanceByObj(modify);
        if (isOk > 0) {
            UserWalletLog walletLog = new UserWalletLog();
            walletLog.setBitType(bitName);
            walletLog.setType(WalletLogType.BIT_BACK.code());
            walletLog.setUid(fromUid);
            walletLog.setAmount(applyAmount);
            walletLog.setBalance(balance);
            walletLog.setIsAdds(1);
            walletLog.setCreated(new Date());
            userWalletLogMapper.create(walletLog);
        }
    }
}
