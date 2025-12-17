package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.enums.RebateLogEnum;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.dto.SysUserRebateLogDto;
import com.brsx.torocus.mapper.*;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.ISysUserRebateLogService;
import com.github.pagehelper.PageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service("sysUserRebateLogService")
public class SysUserRebateLogServiceImpl implements ISysUserRebateLogService {

    @Resource
    private SysUserRebateLogMapper sysUserRebateLogMapper;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private UserWalletMapper userWalletMapper;
    @Resource
    private UserWalletLogMapper userWalletLogMapper;
    @Resource
    private OutGameMapper outGameMapper;


    /**
     * 根据ID获取单个数据
     */
    public SysUserRebateLog getById(String id) {
        return sysUserRebateLogMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return sysUserRebateLogMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<SysUserRebateLog> getByMap(Map<String, Object> map) {
        return sysUserRebateLogMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(SysUserRebateLog sysUserRebateLog) {
        return sysUserRebateLogMapper.create(sysUserRebateLog);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(SysUserRebateLog sysUserRebateLog) {
        return sysUserRebateLogMapper.update(sysUserRebateLog);
    }

    /**
     * 游戏账单分利(内部)
     *
     * @param gameLog
     * @return
     */
    @Override
    @Transactional
    public Object rebInGameBill(UserGameLog gameLog) {
        String serviceRate = SysConfigCache.getVal(SysConfigEnum.GAME_SERVICE_RATE.code()).toString();

        BigDecimal depositAmount = gameLog.getDepositAmount();//消耗金额

        //10%手续费。
        BigDecimal baseAmout = depositAmount;
        //总共应该分的金额  10%。
        BigDecimal totalRateAmount = depositAmount.multiply(new BigDecimal(serviceRate));

        Long startUid = gameLog.getStartUid();
        Long recUid = gameLog.getRecUid();

        User startUser = userMapper.selectById(startUid.toString());
        User recUser = null;
        if (recUid != null && recUid.longValue() > 0) {
            recUser = userMapper.selectById(recUid.toString());
        }

        List<User> rebateQueue = new ArrayList<User>();

        if (startUser != null) {
            rebateQueue.add(startUser);
        }
        if (recUser != null) {
            rebateQueue.add(recUser);
        }

        for (User user : rebateQueue) {
            Long agencyId = user.getAgencyId(); //直属代理id
            if (agencyId == null) {
                continue;
            }

            User playerUser = user;//重命名玩家对象
            BigDecimal userRate = playerUser.getRebateRate() == null ? BigDecimal.ZERO : playerUser.getRebateRate();
            SysUser agencyUser = sysUserMapper.selectById(agencyId.toString());//直属二级代理
            SysUser upAgencyUser = sysUserMapper.selectById(agencyUser.getAgencyId().toString());//直属一级代理

            BigDecimal agencyUserRate = agencyUser.getRebateRate();
            BigDecimal upAgencyUserRate = upAgencyUser.getRebateRate();

            //1计算用户
            BigDecimal userAmount = baseAmout.multiply(userRate).setScale(2, BigDecimal.ROUND_DOWN);

            SysUserRebateLog userRebateLog = buildRebateLog(RebateLogEnum.TYPE_USER.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    userAmount,
                    userRate,
                    playerUser.getId(),
                    gameLog);

            sysUserRebateLogMapper.create(userRebateLog);

            if (userAmount.compareTo(BigDecimal.ZERO) > 0) {
                //钱包增加
                UserWallet userWallet = userWalletMapper.selectUserWalletByUid(playerUser.getId());

                UserWallet modifyWallet = new UserWallet();
                modifyWallet.setId(userWallet.getId());
                modifyWallet.setRebateBalance(userWallet.getRebateBalance().add(userAmount));
                modifyWallet.setVersion(userWallet.getVersion());
                int isOk = userWalletMapper.updateBalanceByObj(modifyWallet);

                if (isOk == 0) {
                    throw new RuntimeException("修改钱包失败");
                }

                UserWalletLog userWalletLog = new UserWalletLog();
                userWalletLog.setUid(userWallet.getUid());
                userWalletLog.setCreated(new Date());
                userWalletLog.setBalance(modifyWallet.getRebateBalance());
                userWalletLog.setAmount(userAmount);
                userWalletLog.setIsAdds(1);
                userWalletLog.setBitType(BitNameType.REBATE_BALANCE.code());
                userWalletLog.setType(WalletConstants.REBATE);
                userWalletLogMapper.create(userWalletLog);
            }

            //2计算二级代理
            BigDecimal agencyUserAmount = baseAmout.multiply(agencyUserRate.subtract(userRate)).setScale(2, BigDecimal.ROUND_DOWN);

            SysUserRebateLog agencyUserRebateLog = buildRebateLog(RebateLogEnum.TYPE_D2.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    agencyUserAmount,
                    agencyUserRate,
                    agencyUser.getId(),
                    gameLog);

            sysUserRebateLogMapper.create(agencyUserRebateLog);
            //3计算一级代理
            BigDecimal upAgencyUserAmount = baseAmout.multiply(upAgencyUserRate.subtract(agencyUserRate)).setScale(2, BigDecimal.ROUND_DOWN);

            SysUserRebateLog upAgencyUserRebateLog = buildRebateLog(RebateLogEnum.TYPE_D1.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    upAgencyUserAmount,
                    upAgencyUserRate,
                    upAgencyUser.getId(),
                    gameLog);

            sysUserRebateLogMapper.create(upAgencyUserRebateLog);

            //计算平台
            BigDecimal platformAmount = totalRateAmount.subtract(userAmount).subtract(agencyUserAmount).subtract(upAgencyUserAmount);

            SysUserRebateLog pfRebateLog = buildRebateLog(RebateLogEnum.TYPE_PL.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    platformAmount,
                    null,
                    -1l,
                    gameLog);

            sysUserRebateLogMapper.create(pfRebateLog);
        }

        return true;
    }

    /**
     * 内部游戏列表
     */
    public List<SysUserRebateLogDto> getRebInGameBill(Map<String, Object> params) {
        int pageNo = (int) params.get("pageNo");
        int pageSize = (int) params.get("pageSize");
        PageHelper.startPage(pageNo, pageSize);
        List<SysUserRebateLogDto> list = sysUserRebateLogMapper.selectInRebateLog(params);
        for (SysUserRebateLogDto sysUserRebateLogDto : list) {
            Long cUserId = sysUserRebateLogDto.getcUserId();//玩家id
            Long winUid = sysUserRebateLogDto.getWinUid();//赢家id
            int i = 2;
            if (cUserId.equals(winUid)) {
                i = 1;
                sysUserRebateLogDto.setWinAmount((sysUserRebateLogDto.getDepositAmount()).multiply(new BigDecimal("1.8")));//获得金额
            } else {
                sysUserRebateLogDto.setWinAmount(BigDecimal.ZERO);//获得金额
            }
            sysUserRebateLogDto.setmStatus(i);//输赢
            sysUserRebateLogDto.setRcAmount(sysUserRebateLogDto.getRcAmount());//获得提成
        }
        return list;
    }

    /**
     * 外部游戏列表
     */
    public List<SysUserRebateLogDto> getRebOutGameBill(Map<String, Object> params) {
        int pageNo = (int) params.get("pageNo");
        int pageSize = (int) params.get("pageSize");
        PageHelper.startPage(pageNo, pageSize);
        List<SysUserRebateLogDto> list = sysUserRebateLogMapper.selectOutRebateLog(params);
        for (SysUserRebateLogDto sysUserRebateLogDto : list) {
            if (sysUserRebateLogDto.getmStatus() == 1) {
                sysUserRebateLogDto.setWinAmount((sysUserRebateLogDto.getWin().multiply(new BigDecimal("0.9"))));//获得金额
            } else if (sysUserRebateLogDto.getmStatus() == 2) {
                sysUserRebateLogDto.setWinAmount(BigDecimal.ZERO);//获得金额
            }
            sysUserRebateLogDto.setDepositAmount(sysUserRebateLogDto.getConsume());//押金
            sysUserRebateLogDto.setRcAmount(sysUserRebateLogDto.getRcAmount());//获得提成
        }
        return list;
    }

    /**
     * 构建分利对象
     *
     * @param type
     * @param suid
     * @param user
     * @param baseAmount
     * @param rcAmount
     * @param rate
     * @param rcId
     * @param gameBill
     * @return
     */
    private SysUserRebateLog buildRebateLog(String type,
                                            Long suid,
                                            User user,
                                            BigDecimal baseAmount,
                                            BigDecimal rcAmount,
                                            BigDecimal rate,
                                            Long rcId,
                                            Object gameBill) {

        SysUserRebateLog rebateLog = new SysUserRebateLog();
        rebateLog.setBaseAmount(baseAmount);

        rebateLog.setSUserId(suid);
        rebateLog.setCUserId(user.getId());
        rebateLog.setCUserPhone(user.getPhone().toString());
        rebateLog.setRcId(rcId);

        if (gameBill instanceof UserGameLog) {
            UserGameLog gameLog = (UserGameLog) gameBill;
            rebateLog.setGameId(-1l);
            rebateLog.setGameName(gameLog.getGameName());
            rebateLog.setGameSn("-1");
            rebateLog.setBillId(gameLog.getId());
            rebateLog.setGameFrom(RebateLogEnum.GAME_FROM_IN.code());
        } else if (gameBill instanceof OutGameOglBill) {
            OutGameOglBill outGameOglBill = (OutGameOglBill) gameBill;
            OutGame game = outGameMapper.selectById(outGameOglBill.getGameId());
            rebateLog.setGameId(game.getId());
            rebateLog.setGameName(game.getName());
            rebateLog.setGameSn(game.getSn());
            rebateLog.setBillId(outGameOglBill.getId());
            rebateLog.setGameFrom(RebateLogEnum.GAME_FROM_OUT.code());
        } else {
            throw new RuntimeException("gameBill账单参数类型异常");
        }

        Date now = new Date();

        rebateLog.setGmtCreate(now);
        rebateLog.setGmtCreateYdmstr(DateUtils.getFromToString(now, "yyyy-MM-dd"));
        rebateLog.setGmtCreateYdstr(DateUtils.getFromToString(now, "yyyy-MM"));

        rebateLog.setGmtModified(now);
        rebateLog.setRcAmount(rcAmount);
        rebateLog.setRebateRate(rate);
        rebateLog.setRemarks(null);
        rebateLog.setStatus(1);

        rebateLog.setTxstatus(0);
        rebateLog.setType(type);

        return rebateLog;
    }

    /**
     * 游戏账单分利(外部)
     *
     * @param bill
     * @return
     */
    @Override
    @Transactional
    public Object rebOutGameBill(OutGameOglBill bill) {

        String serviceRate = SysConfigCache.getVal(SysConfigEnum.GAME_SERVICE_RATE.code()).toString();

        BigDecimal depositAmount = bill.getConsume();//消耗金额
        //10%手续费。
        BigDecimal baseAmout = depositAmount;
        //总共应该分的金额  10%。
        BigDecimal totalRateAmount = depositAmount.multiply(new BigDecimal(serviceRate));

        Long uid = bill.getUserId();

        User playuser = userMapper.selectById(uid.toString());

        List<User> rebateQueue = new ArrayList<User>();

        rebateQueue.add(playuser);

        for (User user : rebateQueue) {
            Long agencyId = user.getAgencyId(); //直属代理id
            if (agencyId == null) {
                continue;
            }

            User playerUser = user;//重命名玩家对象
            BigDecimal userRate = playerUser.getRebateRate() == null ? BigDecimal.ZERO : playerUser.getRebateRate();
            SysUser agencyUser = sysUserMapper.selectById(agencyId.toString());//直属二级代理
            SysUser upAgencyUser = sysUserMapper.selectById(agencyUser.getAgencyId().toString());//直属一级代理

            BigDecimal agencyUserRate = agencyUser.getRebateRate();
            BigDecimal upAgencyUserRate = upAgencyUser.getRebateRate();

            //1计算用户
            BigDecimal userAmount = baseAmout.multiply(userRate).setScale(2, BigDecimal.ROUND_DOWN);

            SysUserRebateLog userRebateLog = buildRebateLog(RebateLogEnum.TYPE_USER.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    userAmount,
                    userRate,
                    user.getId(),
                    bill);

            sysUserRebateLogMapper.create(userRebateLog);

            if (userAmount.compareTo(BigDecimal.ZERO) > 0) {
                //钱包增加
                UserWallet userWallet = userWalletMapper.selectUserWalletByUid(playerUser.getId());

                UserWallet modifyWallet = new UserWallet();
                modifyWallet.setId(userWallet.getId());
                modifyWallet.setRebateBalance(userWallet.getRebateBalance().add(userAmount));
                modifyWallet.setVersion(userWallet.getVersion());
                int isOk = userWalletMapper.updateBalanceByObj(modifyWallet);

                if (isOk == 0) {
                    throw new RuntimeException("修改钱包失败");
                }

                UserWalletLog userWalletLog = new UserWalletLog();
                userWalletLog.setUid(userWallet.getUid());
                userWalletLog.setCreated(new Date());
                userWalletLog.setBalance(modifyWallet.getRebateBalance());
                userWalletLog.setAmount(userAmount);
                userWalletLog.setType(WalletConstants.REBATE);
                userWalletLog.setBitType(BitNameType.REBATE_BALANCE.code());
                userWalletLog.setIsAdds(1);
                userWalletLogMapper.create(userWalletLog);
            }

            //2计算二级代理
            BigDecimal agencyUserAmount = baseAmout.multiply(agencyUserRate.subtract(userRate)).setScale(2, BigDecimal.ROUND_DOWN);

            SysUserRebateLog agencyUserRebateLog = buildRebateLog(RebateLogEnum.TYPE_D2.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    agencyUserAmount,
                    agencyUserRate,
                    agencyUser.getId(),
                    bill);

            sysUserRebateLogMapper.create(agencyUserRebateLog);
            //3计算一级代理
            BigDecimal upAgencyUserAmount = baseAmout.multiply(upAgencyUserRate.subtract(agencyUserRate)).setScale(2, BigDecimal.ROUND_DOWN);

            SysUserRebateLog upAgencyUserRebateLog = buildRebateLog(RebateLogEnum.TYPE_D1.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    upAgencyUserAmount,
                    upAgencyUserRate,
                    upAgencyUser.getId(),
                    bill);

            sysUserRebateLogMapper.create(upAgencyUserRebateLog);

            //计算平台
            BigDecimal platformAmount = totalRateAmount.subtract(userAmount).subtract(agencyUserAmount).subtract(upAgencyUserAmount);

            SysUserRebateLog pfRebateLog = buildRebateLog(RebateLogEnum.TYPE_PL.code(),
                    agencyId,
                    playerUser,
                    baseAmout,
                    platformAmount,
                    null,
                    -1l,
                    bill);

            sysUserRebateLogMapper.create(pfRebateLog);
        }

        return true;
    }

}