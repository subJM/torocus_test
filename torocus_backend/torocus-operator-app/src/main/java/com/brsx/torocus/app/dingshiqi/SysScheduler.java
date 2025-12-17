package com.brsx.torocus.app.dingshiqi;

import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.mapper.OutFreeloginAuthcodeMapper;
import com.brsx.torocus.mapper.OutTokenMapper;
import com.brsx.torocus.model.OutFreeloginAuthcode;
import com.brsx.torocus.model.OutToken;
import com.brsx.torocus.model.UserGameLog;
import com.brsx.torocus.service.IUserGameLogService;
import com.brsx.torocus.service.IUserWalletService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.*;

/**
 * 定时器
 *
 * @author Administrator
 */
// @Component
public class SysScheduler {

    private Logger logger = LoggerFactory.getLogger(SysScheduler.class);

    @Autowired
    private IUserGameLogService userGameLogService;
    @Autowired
    private IUserWalletService userWalletService;
    @Autowired
    private OutTokenMapper outTokenMapper;
    @Autowired
    private OutFreeloginAuthcodeMapper outFreeloginAuthcodeMapper;

    /**
     * 游戏结算
     */
    @Scheduled(initialDelay = 1000*2,fixedDelay = 1000*30)
    public void finishGame() {
        logger.info(">>>>>>>>>>>>>>>>>>>>>>开始执行游戏结算任务>>>>>>>>>>>>>>>>>>>>>");
        try {
            List<UserGameLog> userGameLogList = userGameLogService.getExpireGameLog();
            if(userGameLogList.size() == 0){
                return;
            }
            userGameLogService.handleExpireGameLog(userGameLogList);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(">>>>>>>>>>>>>>>>>>>>>>执行游戏结算任务发生异常>>>>>>>>>>>>>>>>>>>>>",e);
        }finally {
            logger.info(">>>>>>>>>>>>>>>>>>>>>>执行游戏结算任务结束>>>>>>>>>>>>>>>>>>>>>");
        }
    }
    
    /**
     * 游戏记录状态变更(邀请类型)
     */
    @Scheduled(initialDelay = 1000*5,fixedDelay = 1000*60*2)
    public void autoChangeExpStatus() {
        
        try {
        	logger.info(">>>>>>>>>>>>>>>>>>>>>>开始游戏记录状态变更(邀请类型)Begin>>>>>>>>>>>>>>>>>>>>>");
            userGameLogService.autoChangeExpStatus();
            logger.info(">>>>>>>>>>>>>>>>>>>>>>开始游戏记录状态变更(邀请类型)End>>>>>>>>>>>>>>>>>>>>>");
        } catch (Exception e) {
            logger.error(">>>>>>>>>>>>>>>>>>>>>>执行游戏记录状态变更(邀请类型)发生异常>>>>>>>>>>>>>>>>>>>>>",e);
        }
    }
    
    /**
     * bit归集
     */
    @Scheduled(initialDelay = 1000*60,fixedDelay = 1000*60*30)
    public void guiji(){
    	try {
    		String onOf = SysConfigCache.getVal(SysConfigEnum.BIT_GUIJI_SWITCH.code()).toString();
    		if (onOf == null || "".equals(onOf)) {
				return;
			}
    		if (!"on".equals(onOf)) {
				return;
			}
    		
    		logger.info(">>>>>>>>>>>>>>>>>>>>>>执行归集  torocus begin>>>>>>>>>>>>>>>>>>>>>");
    		userWalletService.autoguiji(BitCoinConstant.BIT_TOROCUS_TRC20);
    		logger.info(">>>>>>>>>>>>>>>>>>>>>>执行归集  torocus end>>>>>>>>>>>>>>>>>>>>>");
    		
    		//logger.info(">>>>>>>>>>>>>>>>>>>>>>执行归集  ustd begin>>>>>>>>>>>>>>>>>>>>>");
    		//userWalletService.autoguiji(BitCoinConstant.BIT_USDT);
    		//logger.info(">>>>>>>>>>>>>>>>>>>>>>执行归集  ustd end>>>>>>>>>>>>>>>>>>>>>");
		} catch (Exception e) {
			e.printStackTrace();
            logger.error(">>>>>>>>>>>>>>>>>>>>>>执行归集异常>>>>>>>>>>>>>>>>>>>>>",e);
		}
    }
    
    /**
     * 清理外部过期token
     */
    @Scheduled(initialDelay = 1000*40,fixedDelay = 1000*60*40)
    public void clearOutToken(){
        try {
        	logger.info(">>>>>>>>>>>>>>>>>>>>>>开始清理外部过期token  Begin>>>>>>>>>>>>>>>>>>>>>");
        	Map<String, Object> queryMap = new HashMap<String,Object>();
        	List<OutToken> outTokenList = outTokenMapper.selectByMap(queryMap);
            if(outTokenList.isEmpty()){
                return;
            }
            
            Calendar now = Calendar.getInstance();
        	now.add(Calendar.MINUTE, 20);
        	
        	for (OutToken outToken : outTokenList) {
        		
    			if (outToken.getExpireTime() != null && outToken.getExpireTime().before(now.getTime())) {
    				outTokenMapper.delete(outToken.getId());
    			}
    		}
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(">>>>>>>>>>>>>>>>>>>>>>清理外部过期token发生异常>>>>>>>>>>>>>>>>>>>>>",e);
        }finally {
            logger.info(">>>>>>>>>>>>>>>>>>>>>>开始清理外部过期token  end>>>>>>>>>>>>>>>>>>>>>");
        }
    }
    
    /**
     * 清理外部过期免密登录授权码
     */
    @Scheduled(initialDelay = 1000*60,fixedDelay = 1000*60*35)
    public void clearOutFreeLoginCode(){
    	try {
        	logger.info(">>>>>>>>>>>>>>>>>>>>>>清理外部过期免密登录授权码Begin>>>>>>>>>>>>>>>>>>>>>");
        	Map<String, Object> queryMap = new HashMap<String,Object>();
        	List<OutFreeloginAuthcode> codeList = outFreeloginAuthcodeMapper.selectByMap(queryMap);
            if(codeList.isEmpty()){
                return;
            }
             	
        	for (OutFreeloginAuthcode code : codeList) {
        		if (new Integer(0).equals(code.getStatus())) {
        			outFreeloginAuthcodeMapper.delete(code.getId());
        			continue;
				}
    			if (code.getExpireTime() != null && code.getExpireTime().before(new Date())) {
    				outFreeloginAuthcodeMapper.delete(code.getId());
    			}
    		}
        } catch (Exception e) {
            e.printStackTrace();
            logger.error(">>>>>>>>>>>>>>>>>>>>>>清理外部过期免密登录授权码发生异常>>>>>>>>>>>>>>>>>>>>>",e);
        }finally {
            logger.info(">>>>>>>>>>>>>>>>>>>>>>清理外部过期免密登录授权码end>>>>>>>>>>>>>>>>>>>>>");
        }
    }



}
