package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.enums.UserGameLogEnum;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.dto.UserGameDto;
import com.brsx.torocus.dto.UserGameLogDto;
import com.brsx.torocus.mapper.OutGameOglBillMapper;
import com.brsx.torocus.mapper.UserGameLogMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.UserGameLog;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.ISysUserRebateLogService;
import com.brsx.torocus.service.IUserGameLogService;
import org.apache.commons.lang3.RandomUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;


@Service
public class UserGameLogServiceImpl implements IUserGameLogService {

    @Resource
    private UserGameLogMapper userGameLogMapper;

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;
    @Resource
    private ISysUserRebateLogService sysUserRebateLogService;
    @Resource
    private OutGameOglBillMapper outGameOglBillMapper;

    @Override
    public UserGameLog getObjById(String gameLogId) {
        return userGameLogMapper.selectById(gameLogId);
    }


    /**
     * 同意游戏扣钱
     *
     * @param modify
     */
    @Override
    @Transactional
    public Object modifyGameLogObjAndWalletById(UserGameLog modify) {
        int isOk = userGameLogMapper.update(modify);
        if (isOk > 0) {
            BigDecimal depositAmount = modify.getDepositAmount();
            //同意后扣减押金
            Long startUid = modify.getStartUid();
            Long recUid = modify.getRecUid();
            boolean success = false;
            do {
                UserWallet startUserWallet = userWalletMapper.selectUserWalletByUid(startUid);
                UserWallet modifyStartUserWallet = new UserWallet();
                modifyStartUserWallet.setId(startUserWallet.getId());
                modifyStartUserWallet.setGameBalance(startUserWallet.getGameBalance().subtract(depositAmount));
                modifyStartUserWallet.setVersion(startUserWallet.getVersion());
                int startIsOk = userWalletMapper.updateBalanceByObj(modifyStartUserWallet);
                UserWallet recUserWallet = userWalletMapper.selectUserWalletByUid(recUid);
                UserWallet modifyRecUserWallet = new UserWallet();
                modifyRecUserWallet.setId(recUserWallet.getId());
                modifyRecUserWallet.setGameBalance(recUserWallet.getGameBalance().subtract(depositAmount));
                modifyRecUserWallet.setVersion(recUserWallet.getVersion());
                int endIsOk = userWalletMapper.updateBalanceByObj(modifyRecUserWallet);
                if (startIsOk > 0 && endIsOk > 0) {
                    success = true;
                    UserWalletLog userWalletLog1 = new UserWalletLog();
                    userWalletLog1.setUid(startUid);
                    userWalletLog1.setCreated(new Date());
                    userWalletLog1.setBalance(modifyStartUserWallet.getGameBalance());
                    userWalletLog1.setAmount(depositAmount);
                    userWalletLog1.setBitType(BitNameType.GAME_BALANCE.code());
                    userWalletLog1.setIsAdds(0);
                    userWalletLog1.setType(WalletConstants.GAME_CASH_PLEDGE);
                    userWalletLogMapper.create(userWalletLog1);
                    UserWalletLog userWalletLog2 = new UserWalletLog();
                    userWalletLog2.setUid(recUid);
                    userWalletLog2.setCreated(new Date());
                    userWalletLog2.setBalance(modifyStartUserWallet.getGameBalance());
                    userWalletLog2.setAmount(depositAmount);
                    userWalletLog2.setBitType(BitNameType.GAME_BALANCE.code());
                    userWalletLog2.setIsAdds(0);
                    userWalletLog2.setType(WalletConstants.GAME_CASH_PLEDGE);
                    userWalletLogMapper.create(userWalletLog2);
                }
            } while (!success);
        }
        UserGameLog userGameLog = userGameLogMapper.selectById(modify.getId().toString());
        return MsgUtil.success(userGameLog);
    }

    @Override
    public List<UserGameLogDto> getObjByUserId(Map<String, Object> map) {

        List<UserGameLogDto> list = new LinkedList<UserGameLogDto>();
        List<UserGameLog> logList = userGameLogMapper.getByUid(map);

        String serviceRate = SysConfigCache.getVal(SysConfigEnum.GAME_SERVICE_RATE.code()).toString();

        for (UserGameLog userGameLog : logList) {
            UserGameLogDto logDto = new UserGameLogDto();
            BeanUtils.copyProperties(userGameLog, logDto);
            BigDecimal depositAmount = logDto.getDepositAmount();
            BigDecimal winAmount = depositAmount.add(depositAmount);
            winAmount = winAmount.subtract(winAmount.multiply(new BigDecimal(serviceRate)));
            logDto.setWinAmount(winAmount);
            list.add(logDto);
        }
        return list;
    }

    @Override
    public List<UserGameLog> getWaitObjByUserId(Long userId) {
        return userGameLogMapper.getWaitObjByUserId(userId);
    }

    /**
     * 游戏结算
     *
     * @param modify
     */
    @Override
    @Transactional
    public void finishGameLogObjAndWalletById(UserGameLog modify) {
        int isOk = userGameLogMapper.update(modify);
        if (isOk > 0) {
            if (modify.getStatus().toString().equals(UserGameLogEnum.STATUS_3.code())) {
                //游戏结束
                //押金
                BigDecimal depositAmount = modify.getDepositAmount();
                if (modify.getWinUid() != null) {
                    //胜方奖金
                    BigDecimal winnerAmount = depositAmount.multiply(new BigDecimal("2")).multiply(new BigDecimal("0.9"));
                    Long winUid = modify.getWinUid();
                    boolean success = false;
                    do {
                        UserWallet userWallet = userWalletMapper.selectUserWalletByUid(winUid);
                        UserWallet modifyUserWallet = new UserWallet();
                        modifyUserWallet.setId(userWallet.getId());
                        modifyUserWallet.setGameBalance(userWallet.getGameBalance().add(winnerAmount));
                        modifyUserWallet.setVersion(userWallet.getVersion());
                        isOk = userWalletMapper.updateBalanceByObj(modifyUserWallet);
                        if (isOk > 0) {
                            success = true;
                            UserWalletLog userWalletLog = new UserWalletLog();
                            userWalletLog.setUid(winUid);
                            userWalletLog.setCreated(new Date());
                            userWalletLog.setBalance(modifyUserWallet.getGameBalance());
                            userWalletLog.setAmount(winnerAmount);
                            userWalletLog.setType(WalletConstants.GAME_BONUS);
                            userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog);
                        }
                    } while (!success);
                    //进行结算分利
                    UserGameLog gameLog = userGameLogMapper.selectById(modify.getId().toString());
                    sysUserRebateLogService.rebInGameBill(gameLog);
                } else {
                    //平局的情况
                    Long startUid = modify.getStartUid();
                    Long recUid = modify.getRecUid();
                    boolean success = false;
                    do {
                        UserWallet startUserWallet = userWalletMapper.selectUserWalletByUid(startUid);
                        UserWallet modifyStartUserWallet = new UserWallet();
                        modifyStartUserWallet.setId(startUserWallet.getId());
                        modifyStartUserWallet.setGameBalance(startUserWallet.getGameBalance().add(depositAmount));
                        modifyStartUserWallet.setVersion(startUserWallet.getVersion());
                        int startIsOk = userWalletMapper.updateBalanceByObj(modifyStartUserWallet);
                        UserWallet recUserWallet = userWalletMapper.selectUserWalletByUid(recUid);
                        UserWallet modifyRecUserWallet = new UserWallet();
                        modifyRecUserWallet.setId(recUserWallet.getId());
                        modifyRecUserWallet.setGameBalance(recUserWallet.getGameBalance().add(depositAmount));
                        modifyRecUserWallet.setVersion(recUserWallet.getVersion());
                        int endIsOk = userWalletMapper.updateBalanceByObj(modifyRecUserWallet);
                        if (startIsOk > 0 && endIsOk > 0) {
                            success = true;
                            UserWalletLog userWalletLog1 = new UserWalletLog();
                            userWalletLog1.setUid(startUid);
                            userWalletLog1.setCreated(new Date());
                            userWalletLog1.setBalance(modifyStartUserWallet.getGameBalance());
                            userWalletLog1.setAmount(depositAmount);
                            userWalletLog1.setType(WalletConstants.RETURN_GAME_CASH_PLEDGE);
                            userWalletLog1.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog1.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog1);
                            UserWalletLog userWalletLog2 = new UserWalletLog();
                            userWalletLog2.setUid(recUid);
                            userWalletLog2.setCreated(new Date());
                            userWalletLog2.setBalance(modifyRecUserWallet.getGameBalance());
                            userWalletLog2.setAmount(depositAmount);
                            userWalletLog2.setType(WalletConstants.RETURN_GAME_CASH_PLEDGE);
                            userWalletLog2.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog2.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog2);
                        }
                    } while (!success);
                    //平局不结算分利
                }
            }
        }
    }

    @Override
    public List<UserGameLog> getExpireGameLog() {
        return userGameLogMapper.selectExpireGameLog();
    }

    @Override
    public List<UserGameLog> getByMap(Map<String, Object> map) {
        return userGameLogMapper.selectByMap(map);
    }

    @Override
    public List<UserGameDto> getAll() {
        List<UserGameDto> inGameList = userGameLogMapper.selectAll();
        List<UserGameDto> outGameList = outGameOglBillMapper.selectAll();
        inGameList.addAll(outGameList);
        return inGameList;
    }

    @Override
    public List<UserGameDto> getInByUidList(Map<String, Object> pMap) {
        return userGameLogMapper.selectByUidList(pMap);
    }

    @Override
    public List<UserGameDto> getOutByUidList(Map<String, Object> pMap) {
        return outGameOglBillMapper.selectByUidList(pMap);
    }

    /**
     * 定时处理
     */
    @Override
    @Transactional
    public void handleExpireGameLog(List<UserGameLog> userGameLogList) {
        for (UserGameLog userGameLog : userGameLogList) {

            //====================邀请游戏
            if ("invite".equals(userGameLog.getType())) {
                //游戏结束
                //押金
                BigDecimal depositAmount = userGameLog.getDepositAmount();
                Long startUid = userGameLog.getStartUid();
                Long recUid = userGameLog.getRecUid();
                //发起方得分
                Integer startUidScore = userGameLog.getStartUidScore();
                //受邀方得分
                Integer recUidScore = userGameLog.getRecUidScore();
                //胜方奖金
                BigDecimal winnerAmount = depositAmount.multiply(new BigDecimal("2")).multiply(new BigDecimal("0.9"));
                if (startUidScore != null && startUidScore > 0) {
                    //发起方得分大于0,受邀方没得分
                    userGameLog.setWinUid(startUid);
                    userGameLog.setLossUid(recUid);
                    boolean success = false;
                    do {
                        UserWallet userWallet = userWalletMapper.selectUserWalletByUid(startUid);
                        UserWallet modifyUserWallet = new UserWallet();
                        modifyUserWallet.setId(userWallet.getId());
                        modifyUserWallet.setGameBalance(userWallet.getGameBalance().add(winnerAmount));
                        modifyUserWallet.setVersion(userWallet.getVersion());
                        int isOk = userWalletMapper.updateBalanceByObj(modifyUserWallet);
                        if (isOk > 0) {
                            success = true;
                            UserWalletLog userWalletLog = new UserWalletLog();
                            userWalletLog.setUid(startUid);
                            userWalletLog.setCreated(new Date());
                            userWalletLog.setBalance(modifyUserWallet.getGameBalance());
                            userWalletLog.setAmount(winnerAmount);
                            userWalletLog.setType(WalletConstants.GAME_BONUS);
                            userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog);
                        }
                    } while (!success);
                } else if (recUidScore != null && recUidScore > 0) {
                    //受邀方得分大于0,发起方没得分
                    userGameLog.setWinUid(recUid);
                    userGameLog.setLossUid(startUid);
                    boolean success = false;
                    do {
                        UserWallet userWallet = userWalletMapper.selectUserWalletByUid(recUid);
                        UserWallet modifyUserWallet = new UserWallet();
                        modifyUserWallet.setId(userWallet.getId());
                        modifyUserWallet.setGameBalance(userWallet.getGameBalance().add(winnerAmount));
                        modifyUserWallet.setVersion(userWallet.getVersion());
                        int isOk = userWalletMapper.updateBalanceByObj(modifyUserWallet);
                        if (isOk > 0) {
                            success = true;
                            UserWalletLog userWalletLog = new UserWalletLog();
                            userWalletLog.setUid(recUid);
                            userWalletLog.setCreated(new Date());
                            userWalletLog.setBalance(modifyUserWallet.getGameBalance());
                            userWalletLog.setAmount(winnerAmount);
                            userWalletLog.setType(WalletConstants.GAME_BONUS);
                            userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog);
                        }
                    } while (!success);
                } else {
                    //平局的情况
                    boolean success = false;
                    do {
                        UserWallet startUserWallet = userWalletMapper.selectUserWalletByUid(startUid);
                        UserWallet modifyStartUserWallet = new UserWallet();
                        modifyStartUserWallet.setId(startUserWallet.getId());
                        modifyStartUserWallet.setGameBalance(startUserWallet.getGameBalance().add(depositAmount));
                        modifyStartUserWallet.setVersion(startUserWallet.getVersion());
                        int startIsOk = userWalletMapper.updateBalanceByObj(modifyStartUserWallet);
                        UserWallet recUserWallet = userWalletMapper.selectUserWalletByUid(recUid);
                        UserWallet modifyRecUserWallet = new UserWallet();
                        modifyRecUserWallet.setId(recUserWallet.getId());
                        modifyRecUserWallet.setGameBalance(recUserWallet.getGameBalance().add(depositAmount));
                        modifyRecUserWallet.setVersion(recUserWallet.getVersion());
                        int endIsOk = userWalletMapper.updateBalanceByObj(modifyRecUserWallet);
                        if (startIsOk > 0 && endIsOk > 0) {
                            success = true;
                            UserWalletLog userWalletLog1 = new UserWalletLog();
                            userWalletLog1.setUid(startUid);
                            userWalletLog1.setCreated(new Date());
                            userWalletLog1.setBalance(modifyStartUserWallet.getGameBalance());
                            userWalletLog1.setAmount(depositAmount);
                            userWalletLog1.setType(WalletConstants.RETURN_GAME_CASH_PLEDGE);
                            userWalletLog1.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog1.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog1);
                            UserWalletLog userWalletLog2 = new UserWalletLog();
                            userWalletLog2.setUid(recUid);
                            userWalletLog2.setCreated(new Date());
                            userWalletLog2.setBalance(modifyRecUserWallet.getGameBalance());
                            userWalletLog2.setAmount(depositAmount);
                            userWalletLog2.setType(WalletConstants.RETURN_GAME_CASH_PLEDGE);
                            userWalletLog2.setBitType(BitNameType.GAME_BALANCE.code());
                            userWalletLog2.setIsAdds(1);
                            userWalletLogMapper.create(userWalletLog2);
                        }
                    } while (!success);
                }
                userGameLog.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_3.code()));
                userGameLogMapper.update(userGameLog);
                //凭据不分利
                if (!(startUidScore == null && recUidScore == null)) {
                    //结算分利
                    sysUserRebateLogService.rebInGameBill(userGameLog);
                }
            }

            //====================随机匹配
            if ("rdmatch".equals(userGameLog.getType())) {
                Long startUid = userGameLog.getStartUid();
                Long recUId = userGameLog.getRecUid();

                String diceStr = "L";

                UserGameLog modifyLog = new UserGameLog();
                modifyLog.setId(userGameLog.getId());
                modifyLog.setEndTime(new Date());
                modifyLog.setStartUidScore(0);
                Integer recUidScore = 0;
                if (diceStr.equals("W")) {
                    //
                } else {
                    modifyLog.setWinUid(recUId);
                    modifyLog.setLossUid(startUid);

                    recUidScore = RandomUtils.nextInt(recUidScore + 1, recUidScore + 10000);
                    modifyLog.setRecUidScore(recUidScore);
                }

                modifyLog.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_3.code()));

                userGameLogMapper.update(modifyLog);
                //结算
                sysUserRebateLogService.rebInGameBill(userGameLog);
            }
        }
    }

    @Override
    public UserGameLog getObjByMsgId(Long msgId) {
        return userGameLogMapper.selectObjByMsgId(msgId);
    }

    @Override
    public void modify(UserGameLog modify) {
        userGameLogMapper.update(modify);
    }


    @Override
    public void autoChangeExpStatus() {
        // TODO Auto-generated method stub
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("status", 0);
        map.put("type", "invite");
        List<UserGameLog> waitList = userGameLogMapper.selectByMap(map);
        Date now = new Date();
        for (UserGameLog userGameLog : waitList) {
            if (userGameLog.getExpTime() != null) {
                if (now.after(userGameLog.getExpTime())) {
                    UserGameLog logModify = new UserGameLog();
                    logModify.setId(userGameLog.getId());
                    logModify.setModified(now);
                    logModify.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_99.code()));
                    userGameLogMapper.update(logModify);
                }
            }
        }
    }
}
