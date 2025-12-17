package com.brsx.torocus.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.dto.ChatPrivateLogDto;
import com.brsx.torocus.mapper.PrivateMsgMapper;
import com.brsx.torocus.mapper.RedPacketsPrivateMapper;
import com.brsx.torocus.mapper.UserGameLogMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.PrivateMsg;
import com.brsx.torocus.model.RedPacketsPrivate;
import com.brsx.torocus.model.UserGameLog;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IPrivateMsgService;
import com.brsx.torocus.vo.PrivateChatUnPushMsgVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service("privateMsgService")
public class PrivateMsgServiceImpl implements IPrivateMsgService {

    @Resource
    private RedPacketsPrivateMapper redPacketsPrivateMapper;

    @Resource
    private PrivateMsgMapper privateMsgMapper;

    @Resource
    private UserWalletMapper userWalletMapper;

    @Resource
    private UserWalletLogMapper userWalletLogMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private UserGameLogMapper userGameLogMapper;


    /**
     * 根据ID获取单个数据
     */
    public PrivateMsg getById(String id) {
        return privateMsgMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return privateMsgMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<PrivateMsg> getByMap(Map<String, Object> map) {
        return privateMsgMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(PrivateMsg privateMsg) {
        return privateMsgMapper.create(privateMsg);
    }

    /**
     * 新增
     *
     * @return
     */
    @Transactional
    public Map<String, Object> createGameMsg(PrivateMsg privateMsg) {
        int isOk = privateMsgMapper.create(privateMsg);
        if (isOk > 0) {
            UserGameLog userGameLog = new UserGameLog();
            userGameLog.setMsgId(privateMsg.getId());
            userGameLog.setStartUid(privateMsg.getUid());
            userGameLog.setRecUid(privateMsg.getRuid());
            userGameLog.setType("invite");

            userGameLog.setCreated(new Date());

            String content = privateMsg.getContent();
            JSONObject jsonObject = JSONObject.parseObject(content);
            userGameLog.setDepositAmount(new BigDecimal(jsonObject.get("depositAmount").toString()));
            userGameLog.setGameName(jsonObject.get("gameName").toString());
            //等待
            userGameLog.setStatus(0);

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(userGameLog.getCreated());

            calendar.add(Calendar.MINUTE, 10);
            Date expTime = calendar.getTime();
            userGameLog.setExpTime(expTime);
            userGameLogMapper.create(userGameLog);

            Map<String, Object> rMap = new HashMap<>();
            rMap.put("msgId", privateMsg.getId());
            rMap.put("gameLogId", userGameLog.getId());
            rMap.put("depositAmount", userGameLog.getDepositAmount());
            rMap.put("gameStatus", userGameLog.getStatus());

            long interval = userGameLog.getExpTime().getTime() - System.currentTimeMillis();
            if (interval < 0) {
                interval = 0;
            }

            rMap.put("interval", interval);

            return rMap;
        }
        return null;
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(PrivateMsg privateMsg) {
        return privateMsgMapper.update(privateMsg);
    }

    @Override
    public List<ChatPrivateLogDto> getLastAndPushByObject(PrivateChatUnPushMsgVO parameter) {
        List<ChatPrivateLogDto> chatPrivateLogDtos = privateMsgMapper.selectLastAndPushByObject(parameter);
        if (chatPrivateLogDtos.size() > 0) {
            privateMsgMapper.updatePushStateBatch(parameter);
        }
        return chatPrivateLogDtos;
    }

    @Override
    public int getMsgTotalByUser(PrivateChatUnPushMsgVO parameter) {
        return privateMsgMapper.selectMsgTotalByUser(parameter);
    }

    @Override
    public List<PrivateMsg> getChatLogByObject(PrivateChatUnPushMsgVO parameter) {
        List<PrivateMsg> imChatPrivateLogs = privateMsgMapper.selectChatLogByObject(parameter);
        return imChatPrivateLogs;
    }

    @Override
    @Transactional
    public Map<String, Object> saveMessageAndRedPackets(PrivateMsg privateMsg, BigDecimal redPacketsAmount) {
        Map<String, Object> tMap = new HashMap<String, Object>();
        boolean toBreak = false;
        do {
            UserWallet userWallet = userWalletMapper.selectUserWalletByUid(privateMsg.getUid());
            BigDecimal senderBalance = userWallet.getBitTorocusTrc20();
            if (senderBalance.compareTo(redPacketsAmount) >= 0) {
                UserWallet modify = new UserWallet();
                modify.setId(userWallet.getId());
                modify.setModified(new Date());
                modify.setVersion(userWallet.getVersion());
                modify.setBitTorocusTrc20(senderBalance.subtract(redPacketsAmount));
                int ok = userWalletMapper.updateBalanceByObj(modify);
                if (ok > 0) {
                    toBreak = true;
                    Calendar c = Calendar.getInstance();
                    Date now = c.getTime();
                    c.add(Calendar.DAY_OF_MONTH, 1);
                    Date expireTime = c.getTime();
                    this.create(privateMsg);
                    RedPacketsPrivate redPacketsPrivate = new RedPacketsPrivate();
                    redPacketsPrivate.setUid(privateMsg.getUid());
                    redPacketsPrivate.setRuid(privateMsg.getRuid());
                    redPacketsPrivate.setCreated(now);
                    redPacketsPrivate.setStatus(CommonConstants.PRIVATE_REDPACKETS_STATE_WAIT);
                    redPacketsPrivate.setExpireTime(expireTime);
                    redPacketsPrivate.setChatPrivateLogId(privateMsg.getId());
                    redPacketsPrivate.setAmount(redPacketsAmount);
                    redPacketsPrivate.setMessage(privateMsg.getContent());
                    redPacketsPrivateMapper.create(redPacketsPrivate);
                    UserWalletLog userWalletLog = new UserWalletLog();
                    userWalletLog.setAmount(redPacketsAmount);
                    userWalletLog.setCreated(new Date());
                    userWalletLog.setUid(privateMsg.getUid());
                    userWalletLog.setType(WalletConstants.LOG_TYPE_SDPKS);
                    userWalletLog.setBalance(modify.getBitTorocusTrc20());
                    userWalletLog.setBitType(BitNameType.TOROCUS.code());
                    userWalletLog.setIsAdds(0);
                    userWalletLogMapper.create(userWalletLog);
                    tMap.put("success", true);
                    tMap.put("privateMsg", privateMsg);
                    tMap.put("redPacketsPrivate", redPacketsPrivate);

                    String redPacketId = redPacketsPrivate.getId().toString();
                    String redPacketKey = CommonConstants.PRIVATE_RED_PACKET_KEY.concat(redPacketId);
                    stringRedisTemplate.boundValueOps(redPacketKey).set(redPacketId);
                    stringRedisTemplate.boundValueOps(redPacketKey).expire(redPacketsPrivate.getExpireTime().getTime() - System.currentTimeMillis(), TimeUnit.MILLISECONDS);
                }
            } else {
                toBreak = true;
                tMap.put("success", false);
            }
        } while (!toBreak);
        return tMap;
    }
}