package com.brsx.torocus.service.impl;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.WalletLogType;
import com.brsx.torocus.mapper.RedPacketsPrivateMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.RedPacketsPrivate;
import com.brsx.torocus.model.RedPacketsPrivateRecord;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IRedPacketsPrivateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service("redPacketsPrivateService")
public class RedPacketsPrivateServiceImpl implements IRedPacketsPrivateService {

    @Resource
    private RedPacketsPrivateMapper redPacketsPrivateMapper;


    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;



    /**
    * 根据ID获取单个数据
    */
    public RedPacketsPrivate getById(String id){
        return redPacketsPrivateMapper.selectById(id);
    }

    @Override
    public RedPacketsPrivate getRedPacketsByChatLogId(Long id) {
        return redPacketsPrivateMapper.selectRedPacketsByChatLogId(id);
    }

    /**
    * 根据ID删除单个数据
    */
    public int delete(String id){
        return redPacketsPrivateMapper.delete(id);
    }

    /**
    * 获取数据集合
    */
    public List<RedPacketsPrivate> getByMap(Map<String,Object> map){
        return redPacketsPrivateMapper.selectByMap(map);
    }

    /**
    * 新增
    * @return
    */
    public int create(RedPacketsPrivate redPacketsPrivate){
        return redPacketsPrivateMapper.create(redPacketsPrivate);
    }

    /**
    * 更新
    * @return
    */
    public int update(RedPacketsPrivate redPacketsPrivate){
        return redPacketsPrivateMapper.update(redPacketsPrivate);
    }

    @Override
    public void savePrivateRedPackets(RedPacketsPrivate redPacketsPrivate, BigDecimal senderBalance) {
        redPacketsPrivateMapper.create(redPacketsPrivate);
    }

    @Override
    @Transactional
    public void receiveRedPackets(RedPacketsPrivate redPackets) {
        RedPacketsPrivate modifyRedPacket = new RedPacketsPrivate();
        modifyRedPacket.setId(redPackets.getId());
        modifyRedPacket.setStatus(CommonConstants.PRIVATE_REDPACKETS_STATE_RECEIVE);
        modifyRedPacket.setModifyed(new Date());
        redPacketsPrivateMapper.update(modifyRedPacket);
        Long ruid = redPackets.getRuid();
        boolean toBreak = false;
        do {
            UserWallet userWallet = userWalletMapper.selectUserWalletByUid(ruid);
            if(userWallet == null){
                throw new RuntimeException(("用户没有钱包数据"));
            }
            BigDecimal receiverBalance = userWallet.getBitTorocusTrc20();
            UserWallet modifyWallet = new UserWallet();
            modifyWallet.setId(userWallet.getId());
            modifyWallet.setModified(new Date());
            modifyWallet.setVersion(userWallet.getVersion());
            modifyWallet.setBitTorocusTrc20(receiverBalance.add(redPackets.getAmount()));
            int ok = userWalletMapper.updateBalanceByObj(modifyWallet);
            if(ok > 0){
                toBreak = true;
                UserWalletLog userWalletLog = new UserWalletLog();
                userWalletLog.setAmount(redPackets.getAmount());
                userWalletLog.setCreated(new Date());
                userWalletLog.setUid(ruid);
                userWalletLog.setType(WalletConstants.LOG_TYPE_RCPKS);
                userWalletLog.setBalance(modifyWallet.getBitTorocusTrc20());
                userWalletLogMapper.create(userWalletLog);
            }
        }while (!toBreak);
    }

    /**
     * 处理过期红包
     * @param redPacketId
     */
    @Override
    @Transactional
    public void handleRedPacketById(String redPacketId) {
        RedPacketsPrivate redPacketsPrivate = this.getById(redPacketId);
        if(CommonConstants.PRIVATE_REDPACKETS_STATE_WAIT.equals(redPacketsPrivate.getStatus())){
            RedPacketsPrivate modifyRedPacket = new RedPacketsPrivate();
            //红包金额
            BigDecimal amount = redPacketsPrivate.getAmount();
            //发包人Id
            Long sender = redPacketsPrivate.getUid();
            boolean success = false;
            do {
                UserWallet userWallet = userWalletMapper.selectUserWalletByUid(sender);
                BigDecimal balance = userWallet.getBitTorocusTrc20();
                UserWallet modifyUserWallet = new UserWallet();
                modifyUserWallet.setId(userWallet.getId());
                modifyUserWallet.setBitTorocusTrc20(balance.add(amount));
                modifyUserWallet.setModified(new Date());
                modifyUserWallet.setVersion(userWallet.getVersion());
                int isOk = userWalletMapper.updateBalanceByObj(modifyUserWallet);
                if(isOk > 0){
                    success = true;
                    UserWalletLog userWalletLog = new UserWalletLog();
                    userWalletLog.setUid(sender);
                    userWalletLog.setCreated(new Date());
                    userWalletLog.setAmount(amount);
                    userWalletLog.setBalance(modifyUserWallet.getBitTorocusTrc20());
                    userWalletLog.setType(WalletLogType.REDPACKET_RETURN.code());
                    userWalletLogMapper.create(userWalletLog);
                }
            }while (!success);

            modifyRedPacket.setId(redPacketsPrivate.getId());
            modifyRedPacket.setStatus(CommonConstants.PRIVATE_REDPACKETS_STATE_EXPIRE);
            modifyRedPacket.setModifyed(new Date());
            redPacketsPrivateMapper.update(modifyRedPacket);
        }
    }

    @Override
    public RedPacketsPrivate getRedPacketsById(Long redPacketsId) {
        return redPacketsPrivateMapper.selectById(redPacketsId.toString());
    }

    @Override
    public List<RedPacketsPrivateRecord> getPrivateRecord(Map<String, Object> map) {
        return redPacketsPrivateMapper.getPrivateRecord(map);
    }
}