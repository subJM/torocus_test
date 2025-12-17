package com.brsx.torocus.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;

import com.brsx.torocus.common.enums.BitNameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.util.DateUtils;
import com.brsx.torocus.dto.OutGameOglBillDto;
import com.brsx.torocus.mapper.OutGameOglBillMapper;
import com.brsx.torocus.mapper.OutTokenMapper;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.mapper.UserWalletMapper;
import com.brsx.torocus.model.OutGameOglBill;
import com.brsx.torocus.model.OutToken;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IOutGameOglBillService;
import com.brsx.torocus.service.ISysUserRebateLogService;


@Service("outGameOglBillService")
public class OutGameOglBillServiceImpl implements IOutGameOglBillService {

    @Resource
    private OutGameOglBillMapper outGameOglBillMapper;
    @Resource
    private OutTokenMapper outTokenMapper;
    @Resource
    private UserWalletMapper userWalletMapper;
    @Resource
    private UserWalletLogMapper userWalletLogMapper;
    @Resource
    private ISysUserRebateLogService sysUserRebateLogService;
    
    private Logger logger = LoggerFactory.getLogger(OutGameOglBillServiceImpl.class);


    private static Object noticeLock = new Object();

    /**
     * 根据ID获取单个数据
     */
    public OutGameOglBill getById(String id) {
        return outGameOglBillMapper.selectById(id);
    }

    /**
     * 根据ID删除单个数据
     */
    public int delete(String id) {
        return outGameOglBillMapper.delete(id);
    }

    /**
     * 获取数据集合
     */
    public List<OutGameOglBill> getByMap(Map<String, Object> map) {
        return outGameOglBillMapper.selectByMap(map);
    }

    /**
     * 新增
     *
     * @return
     */
    public int create(OutGameOglBill outGameOglBill) {
        return outGameOglBillMapper.create(outGameOglBill);
    }

    /**
     * 更新
     *
     * @return
     */
    public int update(OutGameOglBill outGameOglBill) {
        return outGameOglBillMapper.update(outGameOglBill);
    }

    /**
     * 接受赛事结果通知
     *
     * @param param
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Object acceptMatchNotice(JSONObject param) {

        synchronized (noticeLock) {
            String token = param.getString("token");
            String matchid = param.getString("matchid");
            String matchname = param.getString("matchname");

            Map<String, Object> tokenQuery = new HashMap<>();
            tokenQuery.put("token", token);

            List<OutToken> tokenList = outTokenMapper.selectByMap(tokenQuery);

            OutToken tokenObj = tokenList.get(0);
            String infos = tokenObj.getInfos();

            JSONObject tokenInfos = JSONObject.parseObject(infos);

            Long gameId = tokenInfos.getLong("gameId");
            String gameSn = tokenInfos.getString("gameSn");
            Long currentUserId = tokenInfos.getLong("userId");
            
            Map<String, Object> query = new HashMap<String, Object>();
            query.put("matchid", matchid);
            query.put("userId", currentUserId);
            
            int count = outGameOglBillMapper.selectUserCountByMap(query);
            if (count > 0) {
            	return false;
			}

            JSONArray bills = param.getJSONArray("bills");
            
            for (Object bill : bills) {
                JSONObject billObj = (JSONObject) bill;
                
                Long userId = billObj.getLong("userId");
                //只处理当前提交人的账单。 其他账单 其他自己会提交
                if (!userId.equals(currentUserId)) {
					continue;
				}
                
                BigDecimal consume = billObj.getBigDecimal("consume");

                BigDecimal win = billObj.getBigDecimal("win");
                Integer mstatus = billObj.getInteger("mstatus");

                OutGameOglBill gameOglBill = new OutGameOglBill();

                gameOglBill.setMatchid(matchid);
                gameOglBill.setMatchname(matchname);
                gameOglBill.setState(1);

                Date now = new Date();
                gameOglBill.setGmtCreate(now);
                gameOglBill.setGmtModified(now);
                gameOglBill.setGmtCreateYdmstr(DateUtils.getFromToString(now, "yyyy-MM-dd"));
                gameOglBill.setGmtCreateYdstr(DateUtils.getFromToString(now, "yyyy-MM"));

                gameOglBill.setGameId(gameId);
                gameOglBill.setGameSn(gameSn);

                gameOglBill.setUserId(userId);
                gameOglBill.setConsume(consume);
                gameOglBill.setMstatus(mstatus);
                gameOglBill.setWin(win);

                outGameOglBillMapper.create(gameOglBill);

                //=========================先扣除 游戏 押金 消耗 流水
                UserWallet userWallet = userWalletMapper.selectUserWalletByUid(userId);

                //-----------------修改钱包数据
                UserWallet modify = new UserWallet();
                modify.setId(userWallet.getId());
                modify.setModified(new Date());
                modify.setVersion(userWallet.getVersion());

                modify.setGameBalance(userWallet.getGameBalance().subtract(gameOglBill.getConsume()));
                int num = userWalletMapper.updateByVrs(modify);
                if (num == 0) {
                	logger.error("入参====>>>>>>=====:" + param.toJSONString());
                	logger.error("钱包原始数据====>>>>>>=====:" + JSONObject.toJSONString(userWallet));
                    throw new RuntimeException("外部游戏结果通知修改钱包金额失败");
                }
                //-----------------增加日志
                UserWalletLog userWalletLog = new UserWalletLog();
                userWalletLog.setUid(userWallet.getUid());
                userWalletLog.setCreated(new Date());
                userWalletLog.setBalance(modify.getGameBalance());
                userWalletLog.setAmount(gameOglBill.getConsume());
                userWalletLog.setType(WalletConstants.GAME_CASH_PLEDGE);
                userWalletLog.setIsAdds(0);
                userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
                userWalletLogMapper.create(userWalletLog);

                //******************************判断输赢状态
                //----赢,钱包增加赢的金额
                if (Integer.valueOf(1).equals(mstatus)) {
                    //重置钱包数据
                    userWallet = userWalletMapper.selectUserWalletByUid(userId);
                    //修改钱包数据
                    modify = new UserWallet();
                    modify.setId(userWallet.getId());
                    modify.setModified(new Date());
                    modify.setVersion(userWallet.getVersion());

                    String serviceRate = SysConfigCache.getVal(SysConfigEnum.GAME_SERVICE_RATE.code()).toString();

                    BigDecimal haveRebAmout = new BigDecimal(serviceRate).multiply(gameOglBill.getWin());
                    BigDecimal shouldBakAmount = gameOglBill.getWin().subtract(haveRebAmout);
                    modify.setGameBalance(userWallet.getGameBalance().add(shouldBakAmount));

                    num = userWalletMapper.updateByVrs(modify);
                    if (num == 0) {
                        throw new RuntimeException("外部游戏结果通知修改钱包金额失败");
                    }

                    //-----------------增加日志
                    UserWalletLog winLog = new UserWalletLog();
                    winLog.setUid(userWallet.getUid());
                    winLog.setCreated(new Date());
                    winLog.setBalance(modify.getGameBalance());
                    winLog.setAmount(shouldBakAmount);
                    winLog.setType(WalletConstants.GAME_BONUS);
                    winLog.setBitType(BitNameType.GAME_BALANCE.code());
                    winLog.setIsAdds(1);
                    userWalletLogMapper.create(winLog);
                }

                //开始分利
                sysUserRebateLogService.rebOutGameBill(gameOglBill);
            }

        }

        return true;
    }

    @Override
    public List<OutGameOglBillDto> getOutGame(Map<String, Object> map) {
        List<OutGameOglBillDto> outGameOglBillDto = outGameOglBillMapper.selectOutGame(map);
        if (!CollectionUtils.isEmpty(outGameOglBillDto)) {
            for (OutGameOglBillDto ob : outGameOglBillDto) {
                ob.setWinAmount(ob.getWinAmount().multiply(new BigDecimal("0.9")));
            }
        }
        return outGameOglBillDto;
    }
}