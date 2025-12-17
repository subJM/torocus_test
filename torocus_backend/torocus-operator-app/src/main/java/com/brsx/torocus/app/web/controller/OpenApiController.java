package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.constant.BitCoinConstant;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.BitNameType;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.util.*;
import com.brsx.torocus.common.util.bitcoin.ZtpayUtil;
import com.brsx.torocus.mapper.OutFreeloginAuthcodeMapper;
import com.brsx.torocus.mapper.OutGameMapper;
import com.brsx.torocus.mapper.OutTokenMapper;
import com.brsx.torocus.mapper.UserOutGameLogMapper;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.util.*;


@Controller
@RequestMapping("openapi")
public class OpenApiController {

    private static final String SUCCESS = "success";
    private static final String FAIL = "FAIL";

    @Autowired
    private IUserWalletService userWalletService;
    @Resource
    private OutTokenMapper outTokenMapper;
    @Resource
    private OutGameMapper outGameMapper;
    @Autowired
    private IUserService userService;
    @Autowired
    private IOutGameOglBillService outGameOglBillService;
    @Autowired
    private ILogService logService;
    @Resource
    private OutFreeloginAuthcodeMapper outFreeloginAuthcodeMapper;

    private Logger logger = LoggerFactory.getLogger(OpenApiController.class);

    /**
     * 比特币交易通知地址
     *
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "bit/notice", method = RequestMethod.POST)
    public Object bitNotice(HttpServletRequest request) {
        //先读取消息体
        StringBuffer sb = new StringBuffer();
        try {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(request.getInputStream()));
            String temp = null;
            while ((temp = bufferedReader.readLine()) != null) {
                sb.append(temp);
            }
            bufferedReader.close();
        } catch (IOException e) {
            logger.info("############bit notice>>>>>读取post请求流消息体失败<<<<<<<bit notice############");
            return FAIL;
        }
        if (sb.toString().equals("")) {
            //如果post消息体是空的，则来读取傻逼式的传参数
            try {
                Enumeration<String> parameterNames = request.getParameterNames();
                while (parameterNames.hasMoreElements()) {
                    String pname = parameterNames.nextElement();
                    String value = request.getParameter(pname);
                    //System.out.println("参数名称:=" + pname);
                    //System.out.println("参数值:=" + value);
                    if (pname.contains("appid")
                            && pname.contains(ZtpayUtil.Appid)
                            && pname.contains("sign")
                            && pname.contains("name")) {
                        sb.append(pname);
                        break;
                    }
                }
            } catch (Exception e) {
                logger.info("############bit notice>>>>>读取sb传参方式失败<<<<<<<bit notice############");
            }
        }
        if (sb.toString().equals("")) {
            return FAIL;
        }
        try {
            logger.info("############bit notice>>>>>" + sb.toString() + "<<<<<<<bit notice############");
            userWalletService.bitNoticeNew(sb.toString());
        } catch (Exception e) {
            logger.error("==========bit notice eorr===========", e);
            return FAIL;
        }

        return SUCCESS;
    }


    /**
     * 授权登录
     *
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/user/auth", method = RequestMethod.POST)
    public Object userAuth(HttpServletRequest request) {

    	I18nMessageUtil.initCurrentEvn(Locale.US);
    	
        logService.storeExtInvokLog(request, null);//记录日志

        String gsn = request.getParameter("gsn");
//        String sign = request.getParameter("sign");
        String timestamp = request.getParameter("timestamp");
        String account = request.getParameter("account");
        String password = request.getParameter("password");

//        if (StringUtils.isBlank(gsn)
//                || StringUtils.isBlank(sign)
//                || StringUtils.isBlank(timestamp)
//                || StringUtils.isBlank(account)
//                || StringUtils.isBlank(password)) {
//            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()));
//        }

        try {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("sn", gsn);
            List<OutGame> gamelist = outGameMapper.selectByMap(map);
            if (gamelist.isEmpty()) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":gsn");
            }
            if (!gamelist.get(0).getStatus().equals(new Integer(1))) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":gsn");
            }

            String key = gamelist.get(0).getSk();
            Long gameId = gamelist.get(0).getId();

            //验证时间戳范围有效性
            long timestampLongValue = 0L;
            try {
                timestampLongValue = Long.valueOf(timestamp);
            } catch (Exception e) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":timestamp");
            }
            if (Math.abs(System.currentTimeMillis() - timestampLongValue) > 2 * 60 * 60 * 1000) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":timestamp");
            }

            //验证 签名
            Enumeration<String> pnames = request.getParameterNames();
            Map<String, String> paramMap = new HashMap<String, String>(32);
            while (pnames.hasMoreElements()) {
                String pname = pnames.nextElement();
                String value = request.getParameter(pname);
                if (value != null && !"".equals(value)) {
                    paramMap.put(pname, value);
                }
            }

//            boolean vilaidSign = SignUtil.vilaidSign(paramMap, key);
//            if (!vilaidSign) {
//                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":sign");
//            }

            Map<String, Object> pMap = new HashMap<>();
            pMap.put("phone", account.trim());
            List<User> userList = userService.getByMap(pMap);
            if (userList.isEmpty()) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":account");
            }

            if (!AES.encrypt(password).equals(userList.get(0).getPassword())) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":password");
            }
            
            Long userId = userList.get(0).getId();

            
            OutToken token = OutApiUtil.createOutToken(gsn, gameId, userId);
            outTokenMapper.create(token);

            JSONObject result = new JSONObject();
            result.put("token", token.getToken());
            result.put("expireTime", token.getExpireTime().getTime());
            
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error("==========userAuth eorr===========", e);
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_API_ERROR.value()));
        }

    }

    /**
     * 刷新 token
     *
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/user/auth/refresh", method = RequestMethod.POST)
    public Object userAuthRefresh(HttpServletRequest request) {
    	
    	I18nMessageUtil.initCurrentEvn(Locale.US);
    	
        logService.storeExtInvokLog(request, null);//记录日志

        String token = request.getParameter("token");
        String sign = request.getParameter("sign");
        if (StringUtils.isBlank(token) || StringUtils.isBlank(sign)) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()));
        }
        try {
            OutToken tokenObj = getToken(token);
            //======验证token
            if (!checkToken(tokenObj)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":token");
            }
            String infos = tokenObj.getInfos();
            JSONObject infosJS = JSONObject.parseObject(infos);
            Long gameId = infosJS.getLong("gameId");

            OutGame outGame = outGameMapper.selectById(gameId);
            //======验证签名
            if (!checkSign(outGame.getSk(), request)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":sign");
            }

            String newTokenStr = UUID.randomUUID().toString().replace("-", "");

            OutToken tokenModify = new OutToken();
            tokenModify.setId(tokenObj.getId());
            tokenModify.setGmtModified(new Date());
            tokenModify.setToken(newTokenStr);

            Calendar expire = Calendar.getInstance();
            expire.setTime(tokenObj.getExpireTime());
            expire.add(Calendar.HOUR_OF_DAY, 4);

            tokenModify.setExpireTime(expire.getTime());

            outTokenMapper.update(tokenModify);


            JSONObject result = new JSONObject();
            result.put("token", tokenModify.getToken());
            result.put("expireTime", tokenModify.getExpireTime().getTime());
            
            return MsgUtil.success(result);
        } catch (Exception e) {
            logger.error("==========userAuthRefresh eorr===========", e);
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_API_ERROR.value()));
        }
    }

    /**
     * 个人信息
     *
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/user/info", method = RequestMethod.POST)
    public Object userInfo(HttpServletRequest request) {
    	I18nMessageUtil.initCurrentEvn(Locale.US);
    	
        logService.storeExtInvokLog(request, null);//记录日志

        String token = request.getParameter("token");
        if (StringUtils.isBlank(token)) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()));
        }
        try {
            OutToken tokenObj = getToken(token);
            //======验证token
            if (!checkToken(tokenObj)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":token");
            }
            String infos = tokenObj.getInfos();
            JSONObject infosJS = JSONObject.parseObject(infos);
            Long userId = infosJS.getLong("userId");
            
            return userService.outInfo(userId);
        } catch (Exception e) {
            logger.error("==========userInfo eorr===========", e);
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_API_ERROR.value()));
        }
    }


    /**
     * 游戏结果通知接口
     *
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/match/result/notice", method = RequestMethod.POST)
    public Object matchResultNotice(HttpServletRequest request) {

        try {
        	I18nMessageUtil.initCurrentEvn(Locale.US);
        	
            StringBuilder sb = new StringBuilder();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(request.getInputStream()));
            String temp = null;
            while ((temp = bufferedReader.readLine()) != null) {
                sb.append(temp);
            }
            bufferedReader.close();

            logService.storeExtInvokLog(request, sb.toString());//记录日志

            if (sb.toString().equals("")) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()));
            }

            JSONObject param = JSONObject.parseObject(sb.toString());

            String token = param.getString("token");
            OutToken tokenObj = getToken(token);
            //======验证token
            if (!checkToken(tokenObj)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":token");
            }
            
            String matchid = param.getString("matchid");
            if (StringUtils.isBlank(matchid)) {
            	return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()) + ":matchid");
			}
            
            outGameOglBillService.acceptMatchNotice(param);
            
            return MsgUtil.success();
        } catch (Exception e) {
            logger.error("==========matchResult eorr===========", e);
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_API_ERROR.value()));
        }

    }

    /**
     * 免密授权登录
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/use/auth/free", method = RequestMethod.POST)
    public Object userAuthFree(HttpServletRequest request) {
    	
    	logService.storeExtInvokLog(request, null);//记录日志
    	
    	I18nMessageUtil.initCurrentEvn(Locale.US);

    	String gsn = request.getParameter("gsn");
        String preToken = request.getParameter("preToken");
        String sign = request.getParameter("sign");
        String timestamp = request.getParameter("timestamp");
        
        if (StringUtils.isBlank(preToken)
                || StringUtils.isBlank(sign)
                || StringUtils.isBlank(gsn)
                || StringUtils.isBlank(timestamp)) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()));
        }
        
        try {
        	//============================================验证时间戳范围有效性
            long timestampLongValue = 0L;
            try {
                timestampLongValue = Long.valueOf(timestamp);
            } catch (Exception e) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":timestamp");
            }
            if (Math.abs(System.currentTimeMillis() - timestampLongValue) > 2 * 60 * 60 * 1000) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":timestamp expire");
            }
        	
            //**********************************************验证gsn有效性
        	Map<String, Object> map = new HashMap<String, Object>();
            map.put("sn", gsn);
            List<OutGame> gamelist = outGameMapper.selectByMap(map);
            if (gamelist.isEmpty()) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":gsn");
            }
            
            OutGame outGame = gamelist.get(0);
            
            if (!outGame.getStatus().equals(new Integer(1))) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":game locked");
            }
            
            String key = outGame.getSk();
        	
            //-----------------------------验证 签名bengin
            Map<String, String> paramMap = new HashMap<String, String>(32);
            paramMap.put("gsn", gsn);
            paramMap.put("preToken", preToken);
            paramMap.put("sign", sign);
            paramMap.put("timestamp", timestamp);
            
            boolean vilaidSign = SignUtil.vilaidSign(paramMap, key);
            if (!vilaidSign) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":sign");
            }
            //-----------------------------验证 签名end
        	//*****************************验证授权码 begin      	
        	Map<String, Object> preTokenmap = new HashMap<String, Object>();
        	preTokenmap.put("token", preToken);
			List<OutFreeloginAuthcode> list = outFreeloginAuthcodeMapper.selectByMap(preTokenmap);
			if (list.isEmpty()) {
				return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":preToken");
			}
        	
            OutFreeloginAuthcode nowfreeloginAuthcode = list.get(0);
			
			Date now = new Date();
			
			if (nowfreeloginAuthcode.getExpireTime().before(now) || new Integer(0).equals(nowfreeloginAuthcode.getStatus())) {
				return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":preToken expire");
			}
			//*****************************验证授权码 end
			
			//修改授权码为失效
			OutFreeloginAuthcode authcodeModify = new OutFreeloginAuthcode();
			authcodeModify.setId(nowfreeloginAuthcode.getId());
			authcodeModify.setGmtModified(now);
			authcodeModify.setStatus(0);
			outFreeloginAuthcodeMapper.update(authcodeModify);
        	
            JSONObject jsonObject = JSONObject.parseObject(nowfreeloginAuthcode.getInfos());
			
			String preGsn = jsonObject.getString("gsn");
			Long gameId = jsonObject.getLong("gameId");
			Long userId = jsonObject.getLong("userId");
	        
	        OutToken token = OutApiUtil.createOutToken(preGsn, gameId, userId);

	        outTokenMapper.create(token);
        	
	        JSONObject result = new JSONObject();
            result.put("token", token.getToken());
            result.put("expireTime", token.getExpireTime().getTime());
        	
	        return MsgUtil.success(result);
		} catch (Exception e) {
			logger.error("==========freeLoginAuthCodeGet eorr===========", e);
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_API_ERROR.value()));
		}
    }
    
    private OutToken getToken(String token) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("token", token);
        List<OutToken> resultList = outTokenMapper.selectByMap(map);
        if (resultList.isEmpty()) {
            return null;
        } else {
            return resultList.get(0);
        }
    }

    private boolean checkToken(OutToken tokenInfo) {
        if (tokenInfo == null) {
            return false;
        } else {
            Date expireTime = tokenInfo.getExpireTime();
            if (new Date().after(expireTime)) {
                return false;
            }
        }

        return true;
    }

    private boolean checkSign(String key, HttpServletRequest request) {
        Enumeration<String> pnames = request.getParameterNames();
        Map<String, String> paramMap = new HashMap<String, String>(32);
        while (pnames.hasMoreElements()) {
            String pname = pnames.nextElement();
            String value = request.getParameter(pname);
            if (value != null && !"".equals(value)) {
                paramMap.put(pname, value);
            }
        }

        return SignUtil.vilaidSign(paramMap, key);
    }


    /**
     * 三国游戏兑换
     *
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/use/amount/sguo", method = RequestMethod.POST)
    public Object sguoInBitsAmount(HttpServletRequest request) {

        logService.storeExtInvokLog(request, null);//记录日志
        I18nMessageUtil.initCurrentEvn(Locale.US);

        String gsn = request.getParameter("gsn");
        String token = request.getParameter("token");

        OutToken tokenObj = getToken(token);
        //======验证token
        if (!checkToken(tokenObj)) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":token erro");
        }

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("sn", gsn);
        List<OutGame> gamelist = outGameMapper.selectByMap(map);
        if (gamelist.isEmpty()) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":game erro");
        }
        if (!gamelist.get(0).getStatus().equals(new Integer(1))) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":game stop");
        }

//        String key = gamelist.get(0).getSk();
        //验证 签名
        //-----------------------------验证 签名bengin
//        String sign = request.getParameter("sign");
//        Map<String, String> paramMap = new HashMap<String, String>(32);
//        paramMap.put("gsn", gsn);
//        paramMap.put("sign", sign);
//        boolean vilaidSign = SignUtil.vilaidSign(paramMap, key);
//        if (!vilaidSign) {
//            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":sign erro");
//        }

        //验证通过
        String amount = request.getParameter("amount");
        if(amount==null || amount.equals("")){
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":amount erro");
        }

        String ckStr = request.getParameter("ckStr");
        if(ckStr==null || ckStr.equals("")){
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":ckStr erro");
        }

        BigDecimal nAmount = new BigDecimal(amount);
        String infos = tokenObj.getInfos();
        JSONObject infosJS = JSONObject.parseObject(infos);
        Long userId = infosJS.getLong("userId");

        UserWallet wallet = userWalletService.getUserWalletByUid(userId);

        //2022033117138888
        if(wallet.getBitTorocusTrc20().compareTo(nAmount) == -1) {
            return MsgUtil.failureFarmer(I18nMessageUtil.getI18nMsg(ResponseCode.INS_BALANCE.value()) + ":insufficient funds");
        }

        wallet.setBitTorocusTrc20(wallet.getBitTorocusTrc20().subtract(nAmount));

        synchronized (userWalletService){

            boolean flag = false;
            do{
                if(userWalletService.update(wallet) > 0){
                    flag = true;
                }
            }while (!flag);

            //记录日志
            UserWalletLog userWalletLog = new UserWalletLog();
            userWalletLog.setAmount(nAmount);
            userWalletLog.setBalance(wallet.getBitTorocusTrc20());
            userWalletLog.setUid(userId);
            userWalletLog.setCreated(new Date());
            userWalletLog.setType(WalletConstants.TOROCUS_TO_GAME);
            userWalletLog.setBitType(BitNameType.TOROCUS.code());
            userWalletLog.setIsAdds(0);
            boolean flag1 = false;
            do{
                if(walletLogService.create(userWalletLog) > 0){
                    flag1 = true;
                }
            }while (!flag1);

            //bit log
            UserWalletBittsLog userWalletBittsLog = new UserWalletBittsLog();
            userWalletBittsLog.setToUid(userId);
            userWalletBittsLog.setFromUid(userId);
            userWalletBittsLog.setBitName(BitCoinConstant.BIT_TOROCUS_TRC20);
            userWalletBittsLog.setBitAmount(nAmount);
            userWalletBittsLog.setServiceAmount(BigDecimal.ZERO);
            userWalletBittsLog.setInoutType(BitCoinConstant.OUT_TO_GAME_SGUO);
            userWalletBittsLog.setCreated(new Date());
            userWalletBittsLog.setStatus(BitCoinConstant.STATUS_SUCCESS);
            boolean flag2 = false;
            do{
                if( bittsLogService.saveEntity(userWalletBittsLog) > 0){
                    flag2 = true;
                }
            }while (!flag2);

            Long orderId = System.currentTimeMillis()+userId;
            UserOrderSg userOrderSg = new UserOrderSg();
            userOrderSg.setAmount(nAmount);
            userOrderSg.setBitType("torocus");
            userOrderSg.setOrderId(orderId);
            userOrderSg.setStatus(1);
            userOrderSg.setCreatetime(new Date());
            userOrderSg.setGsn(gsn);
            userOrderSg.setUserId(userId);
            userOrderSg.setCkStr(ckStr);

            boolean flag3 = false;
            do{
                if( userUserOrderSgService.create(userOrderSg) > 0){
                    flag3 = true;
                }
            }while (!flag3);

            Map<String,Object> rsMap = new HashMap<>();
            rsMap.put("orderId",orderId);
            rsMap.put("tor20",wallet.getBitTorocusTrc20());
            return MsgUtil.success(rsMap);
        }
    }

    @ResponseBody
    @RequestMapping(value = "gm/use/amount/order", method = RequestMethod.GET)
    public Object sguoSelectByOrderId(@RequestParam(required = true) String orderId) {
        if (orderId==null || orderId.equals("")) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_NULL_ERROR.value()) + ":param erro");
        }
        Map<String,Object> map = new HashMap<>();
        map.put("orderId",orderId);
        UserOrderSg userOrderSg = userUserOrderSgService.getByOrderId(map);
        if(userOrderSg==null){
            return MsgUtil.failure("No data");
        }
        map.clear();
        map.put("orderId",userOrderSg.getOrderId());
        map.put("status",userOrderSg.getStatus());
        map.put("amount",userOrderSg.getAmount());
        map.put("ckStr",userOrderSg.getCkStr());
        map.put("createTime",userOrderSg.getCreatetime());
        return MsgUtil.success(map);
    }

    @Autowired
    IUserWalletBittsLogService bittsLogService;
    @Autowired
    IUserWalletLogService walletLogService;
    @Autowired
    IUserUserOrderSgService userUserOrderSgService;

    @Resource
    private UserOutGameLogMapper outGameLogMapper;


    /**
     * 游戏金兑换
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/game/balance/swap", method = RequestMethod.POST)
    public Object gameBalanceSwap(HttpServletRequest request) {

        logService.storeExtInvokLog(request, null);//记录日志
        I18nMessageUtil.initCurrentEvn(Locale.US);
        String gsn = request.getParameter("gsn");
        String token = request.getParameter("token");
        OutToken tokenObj = getToken(token);
        //======验证token
        if (!checkToken(tokenObj)) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":token erro");
        }

        Map<String, Object> map = new HashMap<String, Object>();
        map.put("sn", gsn);
        List<OutGame> gamelist = outGameMapper.selectByMap(map);
        if (gamelist.isEmpty()) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":game erro");
        }
        if (!gamelist.get(0).getStatus().equals(new Integer(1))) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":game stop");
        }

        //验证通过
        String gmtType = request.getParameter("type");//进 游戏币转Torocus游戏资产，出  Torocus游戏资产转游戏币(IN,OUT)
        String amount = request.getParameter("amount");//兑换金额
        String rate = request.getParameter("rate");//兑换金额
        if(amount==null || amount.equals("")){
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":amount erro");
        }
        if(gmtType==null || gmtType.equals("")){
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":type erro");
        }
        if(rate==null || rate.equals("")){
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":rate erro");
        }

        BigDecimal nAmount = new BigDecimal(amount);
        String infos = tokenObj.getInfos();
        JSONObject infosJS = JSONObject.parseObject(infos);
        Long userId = infosJS.getLong("userId");
        UserWallet wallet = userWalletService.getUserWalletByUid(userId);
        //记录日志
        UserOutGameLog userOutGameLog = new UserOutGameLog();

        BigDecimal endAmount = BigDecimal.ZERO;
        if(gmtType.equals("IN")){//游戏币 转 Torocus游戏资产
            endAmount = nAmount.divide(new BigDecimal(rate));//除以比例
            wallet.setGameBalance(wallet.getGameBalance().add(endAmount));

            userOutGameLog.setCoinAmount(endAmount);
            userOutGameLog.setGameAmount(nAmount);//变动的游戏币
        }else if(gmtType.equals("OUT")){//Torocus游戏资产转游戏币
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
            userOutGameLog.setGmtType(gmtType);
            userOutGameLog.setCoinBalance(wallet.getGameBalance());
            userOutGameLog.setCreatetime(new Date());

            boolean flag3 = false;
            do{
                if(outGameLogMapper.create(userOutGameLog) > 0){
                    flag3 = true;
                }
            }while (!flag3);

            Map<String,Object> rsMap = new HashMap<>();
            rsMap.put("gameBalance",wallet.getGameBalance());//兑换后游戏资产余额
            return MsgUtil.success(rsMap);
        }
    }

    /**
     * 兑换日志
     * @param request
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "gm/game/balance/logs", method = RequestMethod.POST)
    public Object gameHis(HttpServletRequest request) {
        String gsn = request.getParameter("gsn");
        String token = request.getParameter("token");
        OutToken tokenObj = getToken(token);
        //======验证token
        if (!checkToken(tokenObj)) {
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_DATA_NOT_EXISTS_ERROR.value()) + ":token erro");
        }
        String infos = tokenObj.getInfos();
        JSONObject infosJS = JSONObject.parseObject(infos);
        Long userId = infosJS.getLong("userId");
        Map<String,Object> maps = new HashMap<>();
        maps.put("gameSn",gsn);
        maps.put("userId",userId);
        List<UserOutGameLog> list = outGameLogMapper.selectByUserId(maps);
        return MsgUtil.success(list);
    }
}

