package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.mapper.OutGameMapper;
import com.brsx.torocus.mapper.UserOutGameLogMapper;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.IUserWalletService;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Api(value = "Slot游戏API", tags = "Slot游戏API")
@Controller
@RequestMapping("app/slot")
public class SlotController extends BaseController {
    @Resource
    private OutGameMapper outGameMapper;
    @Resource
    private UserOutGameLogMapper outGameLogMapper;
    @Autowired
    private IUserWalletService userWalletService;

    /**
     * 游戏金兑换
     * @param gsn
     * @param type
     * @param amount
     * @param rate
     * @return
     */
    @ResponseBody
    @PostMapping("swap")
    public Object swap(@RequestParam String gsn,@RequestParam String type,@RequestParam String amount
                        ,@RequestParam String rate,@RequestParam String logNumber) {
        Long userId = getCurrentUserIdApp();
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("sn", gsn);
        List<OutGame> gamelist = outGameMapper.selectByMap(map);
        if (gamelist.isEmpty()) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":game erro");
        }
        if (!gamelist.get(0).getStatus().equals(new Integer(1))) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":game stop");
        }

        BigDecimal nAmount = new BigDecimal(amount);
        UserWallet wallet = userWalletService.getUserWalletByUid(userId);

        //记录日志
        UserOutGameLog userOutGameLog = new UserOutGameLog();
        userOutGameLog.setCoinForward(wallet.getGameBalance());//变动钱的余额

        BigDecimal endAmount = BigDecimal.ZERO;
        if(type.equals("IN")){//游戏币 转 Torocus游戏资产
            endAmount = nAmount.divide(new BigDecimal(rate));//除以比例
            wallet.setGameBalance(wallet.getGameBalance().add(endAmount));
            userOutGameLog.setCoinAmount(endAmount);
            userOutGameLog.setGameAmount(nAmount);//变动的游戏币
        }else if(type.equals("OUT")){//Torocus游戏资产转游戏币
            endAmount = nAmount.multiply(new BigDecimal(rate));//除以比例
            if(wallet.getGameBalance().compareTo(nAmount) == -1) {//余额判断
                return MsgUtil.failureFarmer(I18nMessageUtil.getI18nMsg(ResponseCode.INS_BALANCE.value()) + ":insufficient funds");
            }
            userOutGameLog.setCoinAmount(nAmount);
            userOutGameLog.setGameAmount(endAmount);//变动的游戏币
            wallet.setGameBalance(wallet.getGameBalance().subtract(nAmount));
        }else {
            return MsgUtil.failureFarmer(I18nMessageUtil.getI18nMsg(ResponseCode.ERROR.value()) + ":Wrong type ");
        }

        synchronized (userWalletService){

            boolean flag = false;
            do{
                if(userWalletService.update(wallet) > 0){
                    flag = true;
                }
            }while (!flag);

            userOutGameLog.setUserId(userId);
            userOutGameLog.setGameSn(gsn);
            userOutGameLog.setGmtType(type);
            userOutGameLog.setCoinBalance(wallet.getGameBalance());
            userOutGameLog.setCreatetime(new Date());
            userOutGameLog.setLogNumber(logNumber);
            boolean flag3 = false;
            do{
                if(outGameLogMapper.create(userOutGameLog) > 0){
                    flag3 = true;
                }
            }while (!flag3);

            Map<String,Object> rsMap = new HashMap<>();
            rsMap.put("coinBalance",wallet.getGameBalance());//兑换后游戏资产余额
            return MsgUtil.success(rsMap);
        }
    }
    /**
     * 游戏历史日志
     * @param gsn
     * @return
     */
    @ResponseBody
    @PostMapping("alogs")
    public Object logs(@RequestParam String gsn) {
        Long userId = getCurrentUserIdApp();
        Map<String,Object> maps = new HashMap<>();
        maps.put("gameSn",gsn);
        maps.put("userId",userId);
        List<UserOutGameLog> list = outGameLogMapper.selectByUserId(maps);
        List<UserWalletBittsLogSguo> listRs = new ArrayList<>();
        if(!list.isEmpty()){
            for(UserOutGameLog log : list){
                if(log.getGmtType().equals("OUT")){
                    UserWalletBittsLogSguo logSguo = new UserWalletBittsLogSguo();
                    logSguo.setBitAmount(log.getGameAmount());
                    logSguo.setStatus(1);
                    logSguo.setCreated(log.getCreatetime());
                    listRs.add(logSguo);
                }
            }
        }

        return MsgUtil.success(listRs);
    }


    /**
     * 日志  韩方专用
     * @param gsn
     * @return
     */
    @ResponseBody
    @PostMapping("logs")
    public Object log(@RequestParam String gsn) {
        Long userId = getCurrentUserIdApp();
        Map<String,Object> maps = new HashMap<>();
        maps.put("gameSn",gsn);
        maps.put("userId",userId);
        List<UserOutGameLog> list = outGameLogMapper.selectByUserId(maps);
        return MsgUtil.success(list);
    }
}
