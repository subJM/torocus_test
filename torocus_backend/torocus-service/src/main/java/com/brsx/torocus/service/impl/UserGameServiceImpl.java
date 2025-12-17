package com.brsx.torocus.service.impl;

import java.math.BigDecimal;
import java.util.*;

import javax.annotation.Resource;

import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.mapper.*;
import com.brsx.torocus.model.*;
import org.apache.commons.lang3.RandomUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.enums.UserGameLogEnum;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.service.ISysUserRebateLogService;
import com.brsx.torocus.service.IUserGameService;

@Service(value = "userGameService")
public class UserGameServiceImpl implements IUserGameService {
	
	@Resource
	private UserGameLogMapper userGameLogMapper;
	@Resource
	private UserGameRdheadMapper userGameRdheadMapper;
	@Resource
	private UserWalletMapper userWalletMapper;
	@Resource
	private UserWalletLogMapper userWalletLogMapper;
	@Resource
	private ISysUserRebateLogService sysUserRebateLogService;
	
	/**a
	 * 随机游戏匹配
	 * @param map
	 * @return
	 */
	@Override
	@Transactional
	public Object randomGameMatch(Map<String, String> map) {
		String gameName = map.get("gameName");
		Long startUid = Long.valueOf(map.get("startUid"));
		BigDecimal deposit = new BigDecimal(map.get("deposit"));
		
		//扣除钱包
		UserWallet userWallet = userWalletMapper.selectUserWalletByUid(startUid);
		if (userWallet.getGameBalance().compareTo(deposit) < 0) {
			return MsgUtil.failure(ResponseCode.INS_BALANCE);
		}
		
		Long recUid = -1l;
		
		HashMap<String, Long> idInfo = userGameRdheadMapper.selectMinMaxId();
		Long maxId = idInfo.get("maxId");
		Long minId = idInfo.get("minId");
		if (maxId == null || minId == null) {
			return MsgUtil.failure(ResponseCode.DATA_NOT_EXISTS);
		}
		
		JSONObject info = new JSONObject();
		
		while (true) {
			Long id = RandomUtils.nextLong(minId, maxId);
			
			UserGameRdhead gameRdhead = userGameRdheadMapper.selectById(id);
			
			if (gameRdhead != null) {
				info.put("head", gameRdhead.getPath());
				break;
			}
		}
		
		UserGameLog gameRdLog = new UserGameLog();
		
		gameRdLog.setStartUid(startUid);
		gameRdLog.setRecUid(recUid);
		gameRdLog.setDepositAmount(deposit);
		gameRdLog.setGameName(gameName);
		gameRdLog.setType("rdmatch");
		
		gameRdLog.setStartTime(new Date());
		gameRdLog.setCreated(new Date());
		gameRdLog.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_1.code()));
		
		userGameLogMapper.create(gameRdLog);
		
		info.put("gameLogId", gameRdLog.getId());
		
		Date startTime = gameRdLog.getStartTime();
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startTime);
		calendar.add(Calendar.SECOND, 180);
		
		info.put("startTime", startTime.getTime());
		info.put("endTime", calendar.getTime().getTime());
		
		//-----------------修改钱包数据
		UserWallet modify = new UserWallet();
		modify.setId(userWallet.getId());
		modify.setModified(new Date());
		modify.setVersion(userWallet.getVersion());

		modify.setGameBalance(userWallet.getGameBalance().subtract(gameRdLog.getDepositAmount()));
		int num = userWalletMapper.updateByVrs(modify);
		if (num == 0) {
			throw new RuntimeException("外部游戏结果通知修改钱包金额失败");
		}
		
		//-----------------增加日志
		UserWalletLog userWalletLog = new UserWalletLog();
		userWalletLog.setUid(userWallet.getUid());
		userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
		userWalletLog.setIsAdds(0);
		userWalletLog.setCreated(new Date());
		userWalletLog.setBalance(modify.getGameBalance());
		userWalletLog.setAmount(gameRdLog.getDepositAmount());
		userWalletLog.setType(WalletConstants.GAME_CASH_PLEDGE);
        userWalletLogMapper.create(userWalletLog);

		
		return MsgUtil.success(info);
		
	}
	
	/**
	 * 随机游戏结果
	 * @param map
	 * @return
	 */
	@Override
	@Transactional
	public Object randomGameResult(Map<String, String> map) {
		Long gameLogId = Long.valueOf(map.get("gameLogId"));
		Integer gameScore = Integer.valueOf(map.get("gameScore"));
		Integer recScore = Integer.valueOf(map.get("recScore"));
		
		JSONObject info = new JSONObject();
		
		UserGameLog gameRdLog = userGameLogMapper.selectById(gameLogId.toString());
		if (gameRdLog == null) {
			throw new RuntimeException("随机游戏记录不存在");
		}
		
		Long startUid = gameRdLog.getStartUid();
		Long recUId = gameRdLog.getRecUid();
		
		//控制胜率在40%
		//List<String> diceList = Arrays.asList("W","W","W","W","L","L","L","L","L","L");
		
		//Collections.shuffle(diceList);
		
		String diceStr = "W";
		
		if (gameScore.compareTo(recScore) > 0) {
			diceStr = "W";
		}else {
			diceStr = "L";
		}
		
		UserGameLog modifyLog = new UserGameLog();
		modifyLog.setId(gameRdLog.getId());
		modifyLog.setEndTime(new Date());
		modifyLog.setStartUidScore(gameScore);
		modifyLog.setModified(new Date());
		
		BigDecimal winAmount = BigDecimal.ZERO;
		
		String serviceRate = SysConfigCache.getVal(SysConfigEnum.GAME_SERVICE_RATE.code()).toString();
		BigDecimal totalDeposit = gameRdLog.getDepositAmount().multiply(BigDecimal.valueOf(2));
		winAmount = totalDeposit.subtract(totalDeposit.multiply(new BigDecimal(serviceRate)));
		
		if (diceStr.equals("W")) {
			modifyLog.setWinUid(startUid);
			modifyLog.setLossUid(recUId);
			
			modifyLog.setRecUidScore(recScore);
			
			//=========================先扣除 游戏 押金 消耗 流水
			UserWallet userWallet = userWalletMapper.selectUserWalletByUid(startUid);
			
			//-----------------修改钱包数据
			UserWallet modify = new UserWallet();
			modify.setId(userWallet.getId());
			modify.setModified(new Date());
			modify.setVersion(userWallet.getVersion());

			modify.setGameBalance(userWallet.getGameBalance().add(winAmount));
			int num = userWalletMapper.updateByVrs(modify);
			if (num == 0) {
				throw new RuntimeException("随机游戏结果修改钱包金额失败");
			}
			//-----------------增加日志
			UserWalletLog userWalletLog = new UserWalletLog();
    		userWalletLog.setUid(userWallet.getUid());
    		userWalletLog.setCreated(new Date());
    		userWalletLog.setBalance(modify.getGameBalance());
    		userWalletLog.setAmount(winAmount);
    		userWalletLog.setType(WalletConstants.GAME_BONUS);
    		userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
    		userWalletLog.setIsAdds(1);
            userWalletLogMapper.create(userWalletLog);
		}else {
			modifyLog.setWinUid(recUId);
			modifyLog.setLossUid(startUid);
			
			modifyLog.setRecUidScore(recScore);
		}
		
		modifyLog.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_3.code()));
		
		userGameLogMapper.update(modifyLog);
		//结算
		sysUserRebateLogService.rebInGameBill(gameRdLog);
		
		info.put("result", diceStr);
		info.put("starScore", gameScore);
		info.put("recScore", recScore);
		info.put("winAmount", winAmount);
		
		return MsgUtil.success(info);
	}

	@Resource
	private UserMapper userMapper;
	private static final List<String> diceList = Arrays.asList("W", "W", "W", "L", "L", "L", "L", "L", "L", "L");

	@Override
	@Transactional
	public Object fingerGuessing(UserGameLog userGameLog) {

		if (StringUtils.isBlank(userGameLog.getGameName()) || userGameLog.getDepositAmount() == null) {
			return MsgUtil.failure(ResponseCode.OUT_PARAM_NULL_ERROR);
		}
//
//		//判断游戏钱包是否余额充足
//		UserWallet userWallet = userWalletMapper.selectUserWalletByUid(userGameLog.getStartUid());
//		if (userWallet.getGameBalance().compareTo(userGameLog.getDepositAmount()) < 0) {
//			return MsgUtil.failure(ResponseCode.INS_BALANCE);
//		}
//
//		final String W = "W";
//		JSONObject info = new JSONObject();
//		//随机生成对手头像
//		HashMap<String, Long> idInfo = userGameRdheadMapper.selectMinMaxId();
//		Long maxId = idInfo.get("maxId");
//		Long minId = idInfo.get("minId");
//		if (maxId == null || minId == null) {
//			return MsgUtil.failure(ResponseCode.DATA_NOT_EXISTS);
//		}
//		Long id = RandomUtils.nextLong(minId, maxId);
//		UserGameRdhead gameRdhead = userGameRdheadMapper.selectById(id);
//		info.put("rivalHead", gameRdhead.getPath());
//
//		//比赛结果
//		Collections.shuffle(diceList);
//		String result = diceList.get(0);
//		info.put("result", result);
//
//		int startScore = userWallet.getGameBalance().intValue();
//		int deposit = userGameLog.getDepositAmount().intValue();
//		int recScore = RandomUtils.nextInt(deposit, startScore + 1000);
//		int v = (int) (deposit * 2 * 0.9);
//		Date date = new Date();
//		if (result.equals(W)) {
//			info.put("userBeforeScore", startScore);
//			info.put("userAfterScore", startScore + v - deposit);
//			info.put("userWinAmount", v);
//			info.put("rivalWinAmount", 0);
//			info.put("rivalBeforeScore", recScore);
//			info.put("rivalAfterScore", recScore - deposit);
//			userGameLog.setWinUid(userGameLog.getStartUid());
//			userGameLog.setLossUid(-1L);
//		} else {
//			info.put("userBeforeScore", startScore);
//			info.put("userAfterScore", startScore - deposit);
//			info.put("userWinAmount", 0);
//			info.put("rivalWinAmount", v);
//			info.put("rivalBeforeScore", recScore);
//			info.put("rivalAfterScore", recScore + v - deposit);
//			userGameLog.setWinUid(-1L);
//			userGameLog.setLossUid(userGameLog.getStartUid());
//		}
//		userGameLog.setStartUidScore(startScore);
//		userGameLog.setRecUidScore(recScore);
//		userGameLog.setRecUid(-1L);
//		userGameLog.setType("rdmatch");
//		userGameLog.setStartTime(date);
//		userGameLog.setCreated(date);
//		userGameLog.setStatus(Integer.valueOf(UserGameLogEnum.STATUS_1.code()));
//
//		Calendar calendar = Calendar.getInstance();
//		calendar.setTime(date);
//		calendar.add(Calendar.SECOND, 180);
//		userGameLog.setEndTime(calendar.getTime());
//		//新增游戏记录
//		userGameLogMapper.create(userGameLog);
//
//
//		//修改钱包数据
//		userWallet.setModified(new Date());
//		if (result.equals(W)) {
//			userWallet.setGameBalance(userWallet.getGameBalance().add(new BigDecimal(v - deposit)));
//		} else {
//			userWallet.setGameBalance(userWallet.getGameBalance().subtract(userGameLog.getDepositAmount()));
//		}
//		int num = userWalletMapper.updateByVrs(userWallet);
//		if (num == 0) {
//			throw new RuntimeException("外部游戏结果通知修改钱包金额失败");
//		}
//
//		//增加日志
//		UserWalletLog userWalletLog = new UserWalletLog();
//		userWalletLog.setUid(userWallet.getUid());
//		userWalletLog.setBitType(BitNameType.GAME_BALANCE.code());
//		userWalletLog.setIsAdds(0);
//		userWalletLog.setCreated(new Date());
//		userWalletLog.setBalance(userWallet.getGameBalance());
//		userWalletLog.setAmount(userGameLog.getDepositAmount());
//		userWalletLog.setType(WalletConstants.GAME_CASH_PLEDGE);
//		userWalletLogMapper.create(userWalletLog);

//		User user = userMapper.selectById(userGameLog.getStartUid().toString());
//		info.put("userHead", user.getHeadimgurl() == null ? "" : user.getHeadimgurl());
//		if (result.equals(W)) {
//			//结算
//			sysUserRebateLogService.rebInGameBill(userGameLog);
//
//		}

		JSONObject info = new JSONObject();
		User user = userMapper.selectById(userGameLog.getStartUid().toString());
		info.put("userHead", user.getHeadimgurl() == null ? "" : user.getHeadimgurl());
		return MsgUtil.success(info);

	}
}
