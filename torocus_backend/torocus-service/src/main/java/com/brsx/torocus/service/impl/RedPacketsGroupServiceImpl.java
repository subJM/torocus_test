package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.enums.WalletLogType;
import com.brsx.torocus.common.util.RedPacketsUtil;
import com.brsx.torocus.dto.RedPacketsGroupDto;
import com.brsx.torocus.mapper.RedPacketsGroupDetailMapper;
import com.brsx.torocus.mapper.RedPacketsGroupMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.IRedPacketsGroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;

@Service("redPacketsGroupService")
public class RedPacketsGroupServiceImpl implements IRedPacketsGroupService {

    @Resource
    private RedPacketsGroupMapper redPacketsGroupMapper;

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;

    @Resource
    private RedPacketsGroupDetailMapper redPacketsGroupDetailMapper;



    /**
    * 根据ID获取单个数据
    */
    public RedPacketsGroup getById(String id){
        return redPacketsGroupMapper.selectById(id);
    }

    @Override
    public RedPacketsGroup getRedPacketsByChatLogId(Long id) {
        return redPacketsGroupMapper.selectRedPacketsByChatLogId(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return redPacketsGroupMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<RedPacketsGroup> getByMap(Map<String,Object> map){
        return redPacketsGroupMapper.selectByMap(map);
    }

    @Override
    public List<RedPacketsGroupDto> getByIdAndNickName(Map<String, Object> map) {
        return redPacketsGroupMapper.selectByIdAndNickName(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(RedPacketsGroup redPacketsGroup){
        return redPacketsGroupMapper.create(redPacketsGroup);
    }

    /**
    * 更新
    * @return
    */
    public int update(RedPacketsGroup redPacketsGroup){
        return redPacketsGroupMapper.update(redPacketsGroup);
    }

    @Override
    @Transactional
    public int receiveGroupRedPackets(Long userId, RedPacketsGroup redPacketsGroup) {
        Long redPacketsId = redPacketsGroup.getId();
        BigDecimal redPacketsGroupAmount = redPacketsGroup.getAmount();
        Lock lock = RedPacketsUtil.getLock(redPacketsId.toString());
        try {
            if (lock.tryLock(5L, TimeUnit.SECONDS)) {
                try {
                    int surplusNum = RedPacketsUtil.getSurplusNum(redPacketsId.toString());
                    if(surplusNum >= 1){
                        RedPacketsGroup modifyRedPacketsGroup = new RedPacketsGroup();
                        modifyRedPacketsGroup.setId(redPacketsId);
                        modifyRedPacketsGroup.setModifyed(new Date());
                        modifyRedPacketsGroup.setStatus(surplusNum == 1 ? CommonConstants.GROUP_REDPACKETS_STATE_ALLRECEIVE
                                                                        : CommonConstants.GROUP_REDPACKETS_STATE_PARTRECEIVE);
                        redPacketsGroupMapper.update(modifyRedPacketsGroup);
                        //红包类型
                        String redPacketsGroupType = redPacketsGroup.getType();
                        //领取到的金额
                        BigDecimal rpAmount = RedPacketsUtil.pollAmountNomal(redPacketsId.toString());
                        //领取详情
                        RedPacketsGroupDetail redPacketsGroupDetail = new RedPacketsGroupDetail();
                        redPacketsGroupDetail.setAmount(rpAmount);
                        redPacketsGroupDetail.setRuid(userId);
                        redPacketsGroupDetail.setRedPacketsGroupId(redPacketsId);
                        redPacketsGroupDetail.setCreated(new Date());
                        redPacketsGroupDetail.setType(redPacketsGroupType);
                        if(CommonConstants.RED_PACKET_LUCK.equals(redPacketsGroupType) || CommonConstants.RED_PACKET_ORDINARY.equals(redPacketsGroupType)){
                            //拼手气红包
                            redPacketsGroupDetail.setStatus(CommonConstants.RED_PACKETS_GROUP_DETAIL_SUCCESS);
                            redPacketsGroupDetailMapper.create(redPacketsGroupDetail);
                            boolean toBreak = false;
                            do {
                                UserWallet userWallet = userWalletMapper.selectUserWalletByUid(userId);
                                BigDecimal beforeBalance = userWallet.getBitTorocusTrc20();
                                UserWallet modifyUserWallet = new UserWallet();
                                modifyUserWallet.setBitTorocusTrc20(beforeBalance.add(rpAmount));
                                modifyUserWallet.setVersion(userWallet.getVersion());
                                modifyUserWallet.setId(userWallet.getId());
                                modifyUserWallet.setModified(new Date());
                                int ok = userWalletMapper.updateBalanceByObj(modifyUserWallet);
                                if(ok > 0){
                                    toBreak = true;
                                    UserWalletLog userWalletLog = new UserWalletLog();
                                    userWalletLog.setAmount(rpAmount);
                                    userWalletLog.setCreated(new Date());
                                    userWalletLog.setUid(userId);
                                    userWalletLog.setType(WalletConstants.LOG_TYPE_RCPKS);
                                    userWalletLog.setBalance(modifyUserWallet.getBitTorocusTrc20());
                                    userWalletLog.setBitType(BitNameType.TOROCUS.code());
                                    userWalletLog.setIsAdds(1);
                                    userWalletLogMapper.create(userWalletLog);
                                }
                            }while (!toBreak);
                        }
                        if(CommonConstants.RED_PACKET_THUNDER.equals(redPacketsGroupType)) {
                            //雷值红包
                            redPacketsGroupDetail.setStatus(CommonConstants.RED_PACKETS_GROUP_DETAIL_WAIT);
                            String[] thunderValues = redPacketsGroup.getThunderValues().split(",");
                            String str = rpAmount.toString().split("\\.")[1];
                            String rpMantissa = str.substring(str.length()-1, str.length());
                            Set<String> thunderSet = new HashSet<String>();
                            Collections.addAll(thunderSet, thunderValues);
                            BigDecimal odds = redPacketsGroup.getOdds();
                            if(thunderSet.contains(rpMantissa)) {
                                redPacketsGroupDetail.setIsStepOnThunder(1);
                                redPacketsGroupDetail.setThunderValue(rpMantissa);
                                BigDecimal oddsAmount = odds.multiply(redPacketsGroupAmount);
                                redPacketsGroupDetail.setOddsAmount(oddsAmount);
                                boolean success = false;
                                do {
                                    UserWallet userWallet = userWalletMapper.selectUserWalletByUid(userId);
                                    UserWallet modifyWallet = new UserWallet();
                                    modifyWallet.setId(userWallet.getId());
                                    modifyWallet.setVersion(userWallet.getVersion());
                                    modifyWallet.setModified(new Date());
                                    modifyWallet.setBitTorocusTrc20(userWallet.getBitTorocusTrc20().subtract(oddsAmount));
                                    modifyWallet.setFrozenAmount(userWallet.getFrozenAmount().add(oddsAmount));
                                    int isOk = userWalletMapper.updateBalanceByObj(modifyWallet);
                                    if(isOk > 0){
                                        success = true;
                                        UserWalletLog userWalletLog = new UserWalletLog();
                                        userWalletLog.setAmount(oddsAmount);
                                        userWalletLog.setCreated(new Date());
                                        userWalletLog.setUid(userId);
                                        //类型:赔付
                                        userWalletLog.setType(WalletConstants.LOG_TYPE_CLAIMOUT);
                                        userWalletLog.setBalance(modifyWallet.getBitTorocusTrc20());
                                        userWalletLog.setBitType(BitNameType.TOROCUS.code());
                                        userWalletLog.setIsAdds(0);
                                        userWalletLogMapper.create(userWalletLog);
                                    }
                                }while (!success);
                            }else {
                                redPacketsGroupDetail.setIsStepOnThunder(0);
                            }
                            redPacketsGroupDetailMapper.create(redPacketsGroupDetail);
                            if(surplusNum == 1){
                                //当前是最后一个红包应该结算
                                BigDecimal totalOddAmount = BigDecimal.ZERO;
                                List<RedPacketsGroupDetail> redPacketsGroupDetails = redPacketsGroupDetailMapper.selectByRedPacketsId(redPacketsId);
                                redPacketsGroupDetails.add(redPacketsGroupDetail);
                                List<RedPacketsGroupDetail> updateList = new ArrayList<>();
                                for (RedPacketsGroupDetail detailObj : redPacketsGroupDetails){
                                    RedPacketsGroupDetail update = new RedPacketsGroupDetail();
                                    update.setId(detailObj.getId());
                                    update.setStatus(CommonConstants.RED_PACKETS_GROUP_DETAIL_SUCCESS);
                                    updateList.add(update);
                                    Integer isStep = detailObj.getIsStepOnThunder();
                                    if(isStep > 0){
                                        //应当赔付金额
                                        BigDecimal oddsAmount = detailObj.getOddsAmount();
                                        //赔付金额累加
                                        totalOddAmount = totalOddAmount.add(oddsAmount);
                                    }
                                }
                                if(totalOddAmount.compareTo(BigDecimal.ZERO) > 0){
                                    boolean toBreak = false;
                                    do {
                                        UserWallet userWallet = userWalletMapper.selectById(redPacketsGroup.getUid().toString());
                                        BigDecimal beforeBalance = userWallet.getBitTorocusTrc20();
                                        BigDecimal beforeFrozenAmount = userWallet.getFrozenAmount();
                                        UserWallet modifyUserWallet = new UserWallet();
                                        modifyUserWallet.setBitTorocusTrc20(beforeBalance.add(totalOddAmount));
                                        modifyUserWallet.setFrozenAmount(beforeFrozenAmount.subtract(redPacketsGroup.getAmount()));
                                        modifyUserWallet.setVersion(userWallet.getVersion());
                                        modifyUserWallet.setId(userWallet.getId());
                                        modifyUserWallet.setModified(new Date());
                                        int ok = userWalletMapper.updateBalanceByObj(modifyUserWallet);
                                        if(ok > 0){
                                            toBreak = true;
                                            UserWalletLog userWalletLog = new UserWalletLog();
                                            userWalletLog.setAmount(totalOddAmount);
                                            userWalletLog.setCreated(new Date());
                                            userWalletLog.setUid(redPacketsGroup.getUid());
                                            userWalletLog.setType(WalletConstants.LOG_TYPE_CLAIMOIN);
                                            userWalletLog.setBalance(modifyUserWallet.getBitTorocusTrc20());
                                            userWalletLog.setBitType(BitNameType.TOROCUS.code());
                                            userWalletLog.setIsAdds(1);
                                            userWalletLogMapper.create(userWalletLog);
                                        }
                                    }while (!toBreak);
                                }
                            }
                            RedPacketsUtil.decreaseSurplusNum(redPacketsId.toString());
                            if(RedPacketsUtil.getSurplusNum(redPacketsId.toString()) == 0) {
                                RedPacketsUtil.clear(redPacketsId.toString());
                            }
                        }
                        return 1;
                    }else {
                        return -1;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    lock.unlock();
                }
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * 处理过期红包
     * @param redPacketId
     */
    @Override
    @Transactional
    public void handleRedPacketById(String redPacketId) {
        //红包
        RedPacketsGroup redPacketsGroup = redPacketsGroupMapper.selectById(redPacketId);
        //红包发送人
        Long senderId = redPacketsGroup.getUid();
        //被领取的金额之和
        BigDecimal totalReceiveAmount = BigDecimal.ZERO;
        //退回给发送人的金额
        BigDecimal returnToSenderAmount = BigDecimal.ZERO;
        //红包金额
        BigDecimal redPacketAmount = redPacketsGroup.getAmount();
        //红包领取的详情
        List<RedPacketsGroupDetail> redPacketsGroupDetailList = redPacketsGroupDetailMapper.selectByRedPacketsId(Long.valueOf(redPacketId));
        if(redPacketsGroupDetailList.size() > 0){
            for (RedPacketsGroupDetail redPacketsGroupDetail : redPacketsGroupDetailList){
                BigDecimal amount = redPacketsGroupDetail.getAmount();
                totalReceiveAmount = totalReceiveAmount.add(amount);
            }
        }

        if(totalReceiveAmount.compareTo(redPacketAmount) < 0){
            List<RedPacketsGroupDetail> redPacketsGroupDetailBatch = new ArrayList<RedPacketsGroupDetail>();
            boolean success = false;
            BigDecimal frozenAmount = BigDecimal.ZERO;
            if(CommonConstants.RED_PACKET_THUNDER.equals(redPacketsGroup.getType())){
                returnToSenderAmount = redPacketAmount;
                frozenAmount = redPacketAmount;
                for (RedPacketsGroupDetail redPacketsGroupDetail : redPacketsGroupDetailList){
                    RedPacketsGroupDetail modifyDetail = new RedPacketsGroupDetail();
                    modifyDetail.setId(redPacketsGroupDetail.getId());
                    modifyDetail.setStatus(CommonConstants.RED_PACKETS_GROUP_DETAIL_FAIL);
                    modifyDetail.setModifyed(new Date());
                    redPacketsGroupDetailBatch.add(modifyDetail);
                    redPacketsGroupDetailMapper.updateBatch(redPacketsGroupDetailBatch);
                }
            }else {
                //手气红包或者普通红包
                returnToSenderAmount = redPacketAmount.subtract(totalReceiveAmount);
                frozenAmount = redPacketAmount.subtract(returnToSenderAmount);
            }
            do {
                UserWallet userWallet = userWalletMapper.selectUserWalletByUid(senderId);
                UserWallet modifyWallet = new UserWallet();
                modifyWallet.setId(userWallet.getId());
                modifyWallet.setVersion(userWallet.getVersion());
                modifyWallet.setBitTorocusTrc20(userWallet.getBitTorocusTrc20().add(returnToSenderAmount));
                modifyWallet.setFrozenAmount(userWallet.getFrozenAmount().subtract(frozenAmount));
                modifyWallet.setModified(new Date());
                int isOk = userWalletMapper.updateBalanceByObj(modifyWallet);
                if(isOk > 0){
                    success = true;
                    //记录流水日志
                    UserWalletLog userWalletLog = new UserWalletLog();
                    userWalletLog.setUid(userWallet.getUid());
                    userWalletLog.setAmount(returnToSenderAmount);
                    userWalletLog.setBalance(modifyWallet.getBitTorocusTrc20());
                    userWalletLog.setCreated(new Date());
                    userWalletLog.setType(WalletLogType.REDPACKET_RETURN.code());
                    userWalletLog.setBitType(BitNameType.TOROCUS.code());
                    userWalletLog.setIsAdds(1);
                    userWalletLogMapper.create(userWalletLog);
                }
            }while (!success);

            RedPacketsGroup modifyRedPacketsGroup = new RedPacketsGroup();
            modifyRedPacketsGroup.setId(redPacketsGroup.getId());
            modifyRedPacketsGroup.setStatus(CommonConstants.GROUP_REDPACKETS_STATE_EXPIRE);
            modifyRedPacketsGroup.setModifyed(new Date());
            redPacketsGroupMapper.update(modifyRedPacketsGroup);

            RedPacketsGroupDetail insertDetail = new RedPacketsGroupDetail();
            insertDetail.setRuid(senderId);
            insertDetail.setStatus(CommonConstants.RED_PACKETS_GROUP_DETAIL_SUCCESS);
            insertDetail.setType(CommonConstants.GROUP_REDPACKETS_TYPE_RETURN);
            insertDetail.setAmount(returnToSenderAmount);
            insertDetail.setCreated(new Date());
            redPacketsGroupDetailMapper.create(insertDetail);
        }

    }

    @Override
    public RedPacketsGroup getRedPacketsById(Long redPacketsId) {
        return redPacketsGroupMapper.selectById(redPacketsId.toString());
    }
}