package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.cache.SysConfigCache;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysConfigEnum;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.mapper.UserWalletLogMapper;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserWallet;
import com.brsx.torocus.model.UserWalletLog;
import com.brsx.torocus.service.IAddressGeneratorService;
import com.brsx.torocus.service.IUserService;
import com.brsx.torocus.service.IUserWalletLogService;
import com.brsx.torocus.service.IUserWalletService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 用户钱包表
 *
 * @author A porter
 * @email A porter
 * @date 2020-07-23 18:00:04
 */
@Api(tags = "用户钱包表api")
@Controller
@RequestMapping("userWallet")
public class UserWalletController extends BaseController {

    @Autowired
    private IUserWalletService userWalletService;
    @Autowired
    private IUserService userService;
    @Autowired
    private IAddressGeneratorService addressGeneratorService;

    @Resource
    private IUserWalletLogService walletLogService;

    private final Logger logger = LoggerFactory.getLogger(UserWalletController.class);


    /**
     * 详情
     */
    @ApiOperation(value = "详情", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = UserWallet.class)
    })
    @ResponseBody
    @GetMapping("info")
    public ResultMsg info() {

        try {
            Long userId = getCurrentUserIdApp();
            Object walletInfo = userWalletService.info(userId);
            return MsgUtil.success(walletInfo);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========详情===========", e);
        }
        return MsgUtil.failure();
    }

    /**
     * 주소 생성 API
     * 특정 코인 주소 생성
     * @param coinType 코인 타입 (BTC, ETH, TRX, BNB, SOL, USDT_ERC20, USDT_TRC20)
     * @return 생성된 주소
     */
    @ApiOperation(value = "주소 생성", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功")
    })
    @ResponseBody
    @PostMapping("address/generate")
    public ResultMsg generateAddress(@RequestParam(required = true) String coinType) {
        try {
            Long userId = getCurrentUserIdApp();
            if (userId == null || userId <= 0) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }
            
            if (coinType == null || coinType.trim().isEmpty()) {
                return MsgUtil.failure("코인 타입이 필요합니다");
            }
            
            String address = addressGeneratorService.generateAndSaveAddress(userId, coinType);
            
            if (address != null && !address.trim().isEmpty()) {
                JSONObject result = new JSONObject();
                result.put("address", address);
                result.put("coinType", coinType);
                return MsgUtil.success(result);
            } else {
                return MsgUtil.failure("주소 생성 실패");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========주소 생성 실패===========", e);
            return MsgUtil.failure("주소 생성 실패: " + e.getMessage());
        }
    }

    /**
     * 모든 코인 주소 일괄 생성 API
     * @return 성공 여부
     */
    @ApiOperation(value = "모든 코인 주소 일괄 생성", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功")
    })
    @ResponseBody
    @PostMapping("address/generateAll")
    public ResultMsg generateAllAddresses() {
        try {
            Long userId = getCurrentUserIdApp();
            if (userId == null || userId <= 0) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }
            
            boolean success = addressGeneratorService.generateAllAddresses(userId);
            
            if (success) {
                return MsgUtil.success("모든 주소 생성 완료");
            } else {
                return MsgUtil.failure("일부 주소 생성 실패");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========전체 주소 생성 실패===========", e);
            return MsgUtil.failure("전체 주소 생성 실패: " + e.getMessage());
        }
    }

    /**
     * TRX 划转 BSC
     * @return
     */
    @ResponseBody
    @PostMapping("bit/tsfer")
    public ResultMsg tsfer(@RequestParam(required = true) String amount,
                           @RequestParam(required = true) String paypwd) throws Exception {
        Long userId = getCurrentUserIdApp();
        User user = userService.getById(userId.toString());
        String encryptPwd = AES.encrypt(paypwd);
        if (!encryptPwd.equals(user.getPayPassword())) {
            return MsgUtil.failure(ResponseCode.PPWD_WRONG);
        }

        UserWallet userWallet =userWalletService.getUserWalletByUid(userId);
        BigDecimal nAmount = new BigDecimal(amount);
        if(userWallet.getBitTorocusTrc20().compareTo(nAmount) == -1){
            return MsgUtil.failureFarmer(I18nMessageUtil.getI18nMsg(ResponseCode.INS_BALANCE.value()) + ":insufficient funds");
        }else {

            BigDecimal balace = userWallet.getBitTorocusTrc20().subtract(nAmount);
            userWallet.setBitTorocusTrc20(balace);
            userWallet.setBitTorocusErc20(userWallet.getBitTorocusErc20().add(nAmount));

            if(userWalletService.update(userWallet)>0){
                //记录日志
                UserWalletLog userWalletLog = new UserWalletLog();
                userWalletLog.setAmount(nAmount);
                userWalletLog.setBalance(userWallet.getBitTorocusErc20());
                userWalletLog.setUid(userId);
                userWalletLog.setCreated(new Date());
                userWalletLog.setType(WalletConstants.TOROCUS_TRX_TO_BSC);
                userWalletLog.setBitType(BitNameType.TOROCUS.code());
                userWalletLog.setIsAdds(0);
                walletLogService.create(userWalletLog);
                return MsgUtil.success();
            }else {
                return MsgUtil.failure("transfer err");
            }
        }


    }

    /**
     * 转账
     *
     * @param bitName
     * @param amount
     * @param remark
     * @return
     */
    @ResponseBody
    @PostMapping("bit/transfer")
    public Object bitTransfer(@RequestParam(required = true) String bitName,
                              @RequestParam(required = true) String amount,
                              @RequestParam(required = true) String remark,
                              @RequestParam(required = true) String addr,
                              @RequestParam(required = true) String paypwd) {
        try {

            JSONObject param = new JSONObject();
            if (StringUtils.isNotEmpty(bitName)) {
                param.put("bitName", bitName);
            }
            if (StringUtils.isNotEmpty(amount)) {
                param.put("amount", amount);
            }
            if (StringUtils.isNotEmpty(remark)) {
                param.put("remark", remark);
            }
            if (StringUtils.isNotEmpty(addr)) {
                param.put("addr", addr);
            }

            Long userId = getCurrentUserIdApp();
            param.put("currentUserId", userId);

            User user = userService.getById(userId.toString());

            if(user.getBitstatus().equals("2")){
                return MsgUtil.failure(ResponseCode.BIT_NO_ALLOW);
            }
            String encryptPwd = AES.encrypt(paypwd);
            if (!encryptPwd.equals(user.getPayPassword())) {
                return MsgUtil.failure(ResponseCode.PPWD_WRONG);
            }

            //=====================强制拒绝老的  币种
//            if ("TOROCUS_ERC20".equals(bitName)) {
//                return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
//            }

//            if ("2".equals(user.getBitstatus()) && bitName.equals(BitCoinConstant.BIT_TOROCUS_TRC20)) {
//                return MsgUtil.failure(ResponseCode.BIT_NO_ALLOW);
//            }

            return userWalletService.bitTransfer(param);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========转账===========", e);
        }
        return MsgUtil.failure();
    }

    /**
     * 获取提现限制配置new
     *
     * @return
     */
    @ResponseBody
    @GetMapping("bit/transfer/limitnew")
    public Object bitTransferLimitnew() {
        JSONObject result = new JSONObject();
        //体现手续费,百分比

        //------------------------------------------------
        JSONObject torocus = new JSONObject();
        //最低充值
        torocus.put(SysConfigEnum.BIT_LMT_LOWEST_CZ_TOROCUS.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_CZ_TOROCUS.code()));
        //最低体现
        torocus.put(SysConfigEnum.BIT_LMT_LOWEST_TX_TOROCUS.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_TX_TOROCUS.code()));
        //手续费值
        torocus.put(SysConfigEnum.BIT_LMT_TX_SERVICE_TOROCUS.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_TOROCUS.code()));
        //手续费计算模式
        torocus.put(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_TOROCUS.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_TOROCUS.code()));

        //------------------------------------------------
        JSONObject eth = new JSONObject();
        //最低充值
        eth.put(SysConfigEnum.BIT_LMT_LOWEST_CZ_ETH.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_CZ_ETH.code()));
        //最低体现
        eth.put(SysConfigEnum.BIT_LMT_LOWEST_TX_ETH.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_TX_ETH.code()));
        //手续费值
        eth.put(SysConfigEnum.BIT_LMT_TX_SERVICE_ETH.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_ETH.code()));
        //手续费计算模式
        eth.put(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_ETH.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_ETH.code()));
        //------------------------------------------------
        JSONObject usdt = new JSONObject();
        //最低充值
        usdt.put(SysConfigEnum.BIT_LMT_LOWEST_CZ_USDT.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_CZ_USDT.code()));
        //最低体现
        usdt.put(SysConfigEnum.BIT_LMT_LOWEST_TX_USDT.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_TX_USDT.code()));
        //手续费值
        usdt.put(SysConfigEnum.BIT_LMT_TX_SERVICE_USDT.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_USDT.code()));
        //手续费计算模式
        usdt.put(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_USDT.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_USDT.code()));

        //---------------------------------------------------
        JSONObject btc = new JSONObject();
        //最低充值
        btc.put(SysConfigEnum.BIT_LMT_LOWEST_CZ_BTC.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_CZ_BTC.code()));
        //最低体现
        btc.put(SysConfigEnum.BIT_LMT_LOWEST_TX_BTC.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_TX_BTC.code()));
        //手续费值
        btc.put(SysConfigEnum.BIT_LMT_TX_SERVICE_BTC.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_BTC.code()));
        //手续费计算模式
        btc.put(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_BTC.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_BTC.code()));

        /**
         //---------------------------------------------------
         JSONObject xrp = new JSONObject();
         //最低充值
         xrp.put(SysConfigEnum.BIT_LMT_LOWEST_CZ_XRP.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_CZ_XRP.code()));
         //最低体现
         xrp.put(SysConfigEnum.BIT_LMT_LOWEST_TX_XRP.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_LOWEST_TX_XRP.code()));
         //手续费值
         xrp.put(SysConfigEnum.BIT_LMT_TX_SERVICE_XRP.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_XRP.code()));
         //手续费计算模式
         xrp.put(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_XRP.code(), SysConfigCache.getVal(SysConfigEnum.BIT_LMT_TX_SERVICE_MODE_XRP.code()));
         */


        result.put(BitCoinConstant.BIT_TOROCUS_TRC20, torocus);
        result.put(BitCoinConstant.BIT_TOROCUS_ERC20, torocus);
        // 지원하지 않는 코인 제거 (4개 코인만 지원: USDT_TRC20, TRX, CNM, BNB)
        // result.put("ETH", eth);
        // result.put("USDT_ERC20", usdt);
        // result.put("BTC", btc);
        //result.put(BitCoinConstant.BIT_XRP, xrp);

        return MsgUtil.success(result);
    }

    /**
     * 比特币记录
     *
     * @return
     */
    @ResponseBody
    @GetMapping("bit/log")
    public Object bitLog(@RequestParam(required = true, defaultValue = "1") int pageNo,
                         @RequestParam(required = true, defaultValue = "10") int pageSize,
                         @RequestParam(required = false) String bitName) {
        try {
            JSONObject param = new JSONObject();
            param.put("pageNo", pageNo);
            param.put("pageSize", pageSize);
            if (StringUtils.isNotBlank(bitName)) {
                param.put("bitName", bitName);
            }
            Long userId = getCurrentUserIdApp();
            param.put("uid", userId);
            return userWalletService.bitLog(param);
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("==========比特币记录===========", e);
            return MsgUtil.failure();
        }
    }

    /**
     * torocus코인 게임머니 상호전환
     *
     * @return
     */
    @ResponseBody
    @PostMapping("toro/game/change")
    public Object torocusGameAmountChange(@RequestParam String amount, @RequestParam int type) {
        try {
            Long userId = this.getCurrentUserIdApp();
            BigDecimal amountDecimal = new BigDecimal(amount);
            if(todayPlayGameCount(userId) >10){//일 게임 10회제한
                return MsgUtil.failure("No chance");
            }
            int isOk = 0;
            if (type == 1) {
                isOk = userWalletService.changeTorocusToGameAmount(userId, amountDecimal);
            } else if (type == 2) {
                isOk = userWalletService.changeGameAmountToTorocus(userId, amountDecimal);
            }
            if (isOk == -1) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("ins_balance"));
            } else if (isOk > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    private int todayPlayGameCount(Long userId){
        return  10;
    }

    /**
     * torocus,游戏金,返利金互转
     * type :1torocus->游戏金2游戏金->torocus3torocus->返利金4返利金->torocus5游戏金->返利金6返利金->游戏金
     *
     * @return
     */
    @ResponseBody
    @PostMapping("amount/swap")
    public Object balanceChange(@RequestParam String amount, @RequestParam int type) {
        try {
            Long userId = this.getCurrentUserIdApp();
            BigDecimal amountDecimal = new BigDecimal(amount);
            return userWalletService.swapWalletAmountByType(userId, amountDecimal, type);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }


}
