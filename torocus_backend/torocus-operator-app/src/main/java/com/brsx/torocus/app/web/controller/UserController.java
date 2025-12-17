package com.brsx.torocus.app.web.controller;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.constant.WalletConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.*;
import com.brsx.torocus.dto.UserDto;
import com.brsx.torocus.mapper.OutFreeloginAuthcodeMapper;
import com.brsx.torocus.mapper.OutGameMapper;
import com.brsx.torocus.mapper.OutTokenMapper;
import com.brsx.torocus.model.*;
import com.brsx.torocus.service.IUserComplaintService;
import com.brsx.torocus.service.IUserService;
import com.brsx.torocus.service.IUserWalletLogService;
import com.brsx.torocus.service.IUserWalletService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;


/**
 * 用户表
 *
 * @author yl
 * @email A porter
 * @date 2020-07-27 18:00:04
 */
@Api(value = "用户表", tags = "用户表")
@Controller
@RequestMapping("user")
public class UserController extends BaseController {

	@Autowired
	private IUserService userService;
	@Autowired
	private IUserWalletService userWalletService;
	@Autowired
	private IUserWalletLogService userWalletLogService;
	@Autowired
	private IUserComplaintService userComplaintService;
	@Resource
	private OutTokenMapper outTokenMapper;
	@Resource
	private OutFreeloginAuthcodeMapper outFreeloginAuthcodeMapper;
	@Resource
	private OutGameMapper outGameMapper;
	
	private final Logger logger = LoggerFactory.getLogger(UserController.class);

	/**
	 * @author: yl
	 * @Description: 我的
	 * @Date: 2020/7/27 0027 18:24
	 */
	@ApiOperation(value = "我的", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@ResponseBody
	@GetMapping("me")
	public Object meInfo() {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
            User user = userService.getById(userId.toString());
            logger.warn("/user/me request for uid={}, inviteCode={}", userId, user.getInviteCode());
			user.setPassword(null);
			String payPassword = user.getPayPassword();
			if (StringUtils.isNotBlank(payPassword)){
				user.setPayPassword("******");
			}
            ensureInviteCode(user);
			UserDto userDto = new UserDto();
			BeanUtils.copyProperties(user,userDto);
			UserWallet userWallet = userWalletService.getUserWalletByUid(userId);
			userDto.setGameBalance(userWallet.getGameBalance().toString());
			userDto.setTorocusBalance(userWallet.getBitTorocusErc20().toString());
			BigDecimal totalProceeds = userWalletLogService.getTotalProceedsByUserId(userId);
			userDto.setProceeds(totalProceeds.toString());
			userDto.setRebateBalance(userWallet.getRebateBalance().toPlainString());
			return MsgUtil.success(userDto);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	@GetMapping("test")
	public Object test(){
		List<UserWallet> userWallets = userWalletService.getByMap(null);
		for (UserWallet userWallet : userWallets){
			try{
				userWalletService.initWalletByUid(userWallet.getUid());
			}catch (Exception e){
				e.printStackTrace();
			}
		}
		return MsgUtil.success();
	}

	/**
	 * @author: yl
	 * @Description: 设置昵称
	 * @Date: 2020/7/27 0027 18:28
	 */
	@ApiOperation(value = "设置昵称", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@PostMapping("setNote")
	private Object setNote(@RequestBody User user) {
		try {
			userService.update(user);
			return MsgUtil.success();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	/**
	 * @author: yl
	 * @Description: 钱包
	 * @Date: 2020/7/27 0027 18:30
	 */
	@ApiOperation(value = "我的钱包", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = UserWallet.class)
	})
	@ResponseBody
	@GetMapping("wallet")
	public Object wallet() {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			UserWallet userWallet = userWalletService.getById(userId.toString());
			if (null != userWallet) {
				return MsgUtil.success(userWallet.getBalance());
			} else {
				return MsgUtil.success(new BigDecimal("0.00"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	/**
	 * @author: yl
	 * @Description: 我的账单
	 * @Date: 2020/7/28 0028 9:58
	 */
	@ApiOperation(value = "我的账单", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
	})
	@ResponseBody
	@GetMapping("bill")
	public Object bill(@ApiParam(name = "pageNo", value = "页码,默认1") @RequestParam(required = false,defaultValue = "1") int pageNo,
					   @ApiParam(name = "pageSize", value = "页大小") @RequestParam(required = false,defaultValue = "10") int pageSize) {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (pageNo <= 0) {
				pageNo = 1;
			}
			if (pageSize <= 0) {
				pageSize = 10;
			}
			Map<String, Object> pMap = new HashMap<>();
			pMap.put("uid", userId);
			pMap.put("type",null);
			PageHelper.startPage(pageNo, pageSize);
			List<UserWalletLog> walletLogs = userWalletLogService.getByMap(pMap);
			PageInfo<UserWalletLog> page = new PageInfo<UserWalletLog>(walletLogs);
			JSONObject result = new JSONObject();
			result.put("total", page.getTotal());
			result.put("pageSize", page.getPageSize());
			result.put("totalPage", page.getPages());
			result.put("list", page.getList());
			return MsgUtil.success(result);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}


	/**
	 * @author: yl
	 * @Description: 用户投诉
	 * @Date: 2020/7/28 0028 10:07
	 */
	@ApiOperation(value = "用户投诉", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@PostMapping("complaint")
	private Object complaint(@ApiParam(name = "content", value = "投诉内容") @RequestParam(required = true) String content) {
		try {
			Long userId = this.getCurrentUserIdApp();
			if (null == userId) {
				return MsgUtil.failure(ResponseCode.TIMEOUT);
			}
			UserComplaint userComplaint = new UserComplaint();
			userComplaint.setType(0);
			userComplaint.setUid(userId);
			userComplaint.setContent(content);
			userComplaint.setIsSolve(0);
			userComplaint.setCreated(new Date());
			userComplaintService.create(userComplaint);
			return MsgUtil.success();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	/**
	 * @author: yl
	 * @Description: 编辑资料
	 * @Date: 2020/7/28  15:10
	 */
	@ApiOperation(value = "编辑资料", httpMethod = "POST")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@ResponseBody
	@PostMapping("updateInfo")
	public Object updateInfo(@ApiParam(name = "json格式传参", value = "{\"account\":\"18888888888\",\"headimgurl\":\"路径\",\"nickName\":\"张三\",\"sex\":\"1男 0 女\",\"type\":\"类型,1手机号,2邮箱\",\"age\":\"20\",\"signature\":\"个性签名\"}", required = true) @RequestBody Map<String, Object> map) {
		try {
			Long id = this.getCurrentUserIdApp();
			User user = new User();
			user.setId(id);
			String headimgurl = (String) map.get("headimgurl");
			if (StringUtils.isNotBlank(headimgurl)) {
				user.setHeadimgurl(headimgurl);
			}
			String nickName = (String) map.get("nickName");
			if (StringUtils.isBlank(nickName)) {
				return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10015"));
			}
			user.setNickName(nickName);
			Integer sex = (Integer) map.get("sex");

			if (sex != null) {
				if(sex < 0){
					user.setSex(-1);
				}else {
					user.setSex(sex);
				}
			}
			Integer age = (Integer) map.get("age");
			if (age != null) {
				if(age < 0){
					user.setAge(-1);
				}else {
					user.setAge(age);
				}
			}
			String signature = (String) map.get("signature");
			if (StringUtils.isNotBlank(signature)) {
				user.setSignature(signature);
			}
			user.setModifyed(new Date());
			userService.update(user);
			return MsgUtil.success();
		} catch (
				Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	/**
	 * 列表查询
	 */
	@ApiOperation(value = "列表查询", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@ResponseBody
	@GetMapping("page")
	public Object page(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
	                   @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {

		List<User> list = new ArrayList<User>();
		try {
			if (pageNo <= 0) {
				pageNo = 1;
			}
			if (pageSize <= 0) {
				pageSize = 10;
			}

			Map<String, Object> pMap = new HashMap<String, Object>();

			PageHelper.startPage(pageNo, pageSize);
			list = userService.getByMap(pMap);
			PageInfo<User> page = new PageInfo<User>(list);
			JSONObject result = new JSONObject();
			result.put("total", page.getTotal());
			result.put("pageSize", page.getPageSize());
			result.put("totalPage", page.getPages());
			result.put("list", page.getList());
			return MsgUtil.success(result);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}

	/**
	 * 验证支付密码
	 * @param payPwd
	 * @return
	 */
	@ApiOperation(value = "列表查询", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = User.class)
	})
	@ResponseBody
	@RequestMapping(value = "pay/checkppwd",method = RequestMethod.GET)
	public Object checkppwd(@ApiParam(name = "payPwd", value = "支付密码") @RequestParam String payPwd){
		try {
			Long uid = this.getCurrentUserIdApp();
			User user = userService.getById(uid.toString());
			String payPassword = user.getPayPassword();
			if(StringUtils.isBlank(payPassword)){
				return MsgUtil.failure(ResponseCode.PPWD_NULL);
			}
			if(!payPassword.equals(AES.encrypt(payPwd))) {
				return MsgUtil.failure(ResponseCode.PPWD_WRONG);
			}else {
				return MsgUtil.success();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure(ResponseCode.ERROR);
	}

	/**
	 * 收益记录
	 */
	@ApiOperation(value = "收益记录", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
	})
	@ResponseBody
	@GetMapping("proceeds/log")
	public Object proceedsLog(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
							  @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {


		try {
			if (pageNo <= 0) {
				pageNo = 1;
			}
			if (pageSize <= 0) {
				pageSize = 10;
			}
			Long userId = this.getCurrentUserIdApp();
			Map<String, Object> map = new HashMap<>();
			String[] types = new String[4];
			types[0] = WalletConstants.REBATE;
			types[1] = WalletConstants.INVITE_REWARD;
			types[2] = WalletConstants.BE_INVITE_REWARD;
			types[3] = WalletConstants.SYS_CASH_TO_APP_REBATE;
			map.put("types", types);
			map.put("uid", userId);
			BigDecimal totalRebate = userWalletLogService.getTotalRebateAmountByMap(map);
			PageHelper.startPage(pageNo, pageSize);
			List<UserWalletLog> userWalletLogList = userWalletLogService.getByMap(map);
			PageInfo<UserWalletLog> page = new PageInfo<>(userWalletLogList);
			JSONObject result = new JSONObject();
			result.put("total", page.getTotal());
			result.put("pageSize", page.getPageSize());
			result.put("totalPage", page.getPages());
			result.put("list", page.getList());
			result.put("totalAmount", totalRebate.toPlainString());
			return MsgUtil.success(result);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}


	/**
	 * 收益记录
	 */
	@ApiOperation(value = "划账日志", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = UserWalletLog.class)
	})
	@ResponseBody
	@GetMapping("amount/swap/log")
	public Object swapAmountLog(@ApiParam(name = "pageNo", value = "页数 默认1") @RequestParam(required = false, defaultValue = "1") int pageNo,
							  @ApiParam(name = "pageSize", value = "每页数量 默认10") @RequestParam(required = false, defaultValue = "10") int pageSize) {


		try {
			if (pageNo <= 0) {
				pageNo = 1;
			}
			if (pageSize <= 0) {
				pageSize = 10;
			}
			Long userId = this.getCurrentUserIdApp();
			Map<String, Object> map = new HashMap<>();
			String[] types = new String[8];
			types[0] = WalletConstants.TOROCUS_TO_GAME;
			types[1] = WalletConstants.GAME_FROM_TOROCUS;
			types[2] = WalletConstants.GAME_TO_TOROCUS;
			types[3] = WalletConstants.TOROCUS_FROM_GAME;
			types[4] = WalletConstants.REBATE_TO_TOROCUS;
			types[5] = WalletConstants.TOROCUS_FROM_REBATE;
			types[6] = WalletConstants.REBATE_TO_GAME;
			types[7] = WalletConstants.GAME_FROM_REBATE;
			map.put("types", types);
			map.put("uid", userId);
			PageHelper.startPage(pageNo, pageSize);
			List<UserWalletLog> userWalletLogList = userWalletLogService.getByMap(map);
			PageInfo<UserWalletLog> page = new PageInfo<>(userWalletLogList);
			//UserWallet userWallet = userWalletService.getUserWalletByUid(userId);

			JSONObject result = new JSONObject();
			result.put("total", page.getTotal());
			result.put("pageSize", page.getPageSize());
			result.put("totalPage", page.getPages());
			result.put("list", page.getList());
			//result.put("totalAmount", userWallet.getGameBalance().toPlainString());
			return MsgUtil.success(result);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return MsgUtil.failure();
	}
	
	/**
	 * 外部登陆预授权码校验
	 * @param gsn
	 * @param timestamp
	 * @return
	 */
	@ResponseBody
	@PostMapping("out/login/free/preauth/check")
	public Object outLoginFreePreAuthCheck(@RequestParam(name = "gsn") String gsn,
			                               @RequestParam(name = "timestamp") String timestamp,
			                               @RequestParam(name = "sign") String sign){
		try {
			Long userId = this.getCurrentUserIdApp();
			
			//============================================验证时间戳范围有效性
            long timestampLongValue = 0L;
            try {
                timestampLongValue = Long.valueOf(timestamp);
            } catch (Exception e) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":timestamp");
            }
            if (Math.abs(System.currentTimeMillis() - timestampLongValue) > 18 * 60 * 60 * 1000) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":timestamp expire");
            }
			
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
            Long gameId = outGame.getId();
            
            Map<String, String> paramMap = new HashMap<String, String>(32);
            
            paramMap.put("gsn", gsn);
            paramMap.put("timestamp", timestamp);
            paramMap.put("sign", sign);
            
            boolean vilaidSign = SignUtil.vilaidSign(paramMap, key);
            if (!vilaidSign) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg(ResponseCode.OUT_PARAM_ERROR.value()) + ":sign");
            }
            
            OutFreeloginAuthcode authcode = OutApiUtil.createOutFreeLoginAuthCode(gsn, gameId,userId);
            outFreeloginAuthcodeMapper.create(authcode);
            
            return MsgUtil.success(authcode.getToken());
		} catch (Exception e) {
			logger.error("==========外部登陆预授权码校验 eorr===========", e);
		}
		
		return MsgUtil.failure();
	}

	/**
	 * 外部登陆授权
	 * @param authCode
	 * @return
	 
	@ResponseBody
	@PostMapping("out/login/free/auth")
	public Object outLoginFreeAuth(@RequestParam(name = "authCode") String authCode){
		try {
			Long userId = this.getCurrentUserIdApp();
			
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("token", authCode);
			List<OutFreeloginAuthcode> list = outFreeloginAuthcodeMapper.selectByMap(map);
			if (list.isEmpty()) {
				return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
			}
			
			OutFreeloginAuthcode nowfreeloginAuthcode = list.get(0);
			
			Date now = new Date();
			
			if (nowfreeloginAuthcode.getExpireTime().after(now) || new Integer(0).equals(nowfreeloginAuthcode.getStatus())) {
				return MsgUtil.failure(ResponseCode.PARAM_ILLEGAL);
			}
			
			//修改授权码为失效
			OutFreeloginAuthcode authcodeModify = new OutFreeloginAuthcode();
			authcodeModify.setId(nowfreeloginAuthcode.getId());
			authcodeModify.setGmtModified(now);
			authcodeModify.setStatus(0);
			outFreeloginAuthcodeMapper.update(authcodeModify);
			
			JSONObject jsonObject = JSONObject.parseObject(nowfreeloginAuthcode.getInfos());
			
			String gsn = jsonObject.getString("gsn");
			Long gameId = jsonObject.getLong("gameId");
	        
	        OutToken token = OutApiUtil.createOutToken(gsn, gameId, userId);

	        outTokenMapper.create(token);
	        
	        return MsgUtil.success(token.getToken());
		} catch (Exception e) {
			e.printStackTrace();
		}
		
        return MsgUtil.failure();
    }*/

    /**
     * 保证用户拥有唯一的邀请码
     */
    private void ensureInviteCode(User user) {
        if (user == null || StringUtils.isNotBlank(user.getInviteCode())) {
            return;
        }
        logger.warn("Generating invite code for user {}", user.getId());
        String newCode;
        do {
            newCode = generateInviteCode();
        } while (userService.getByInviteCode(newCode) != null);

        int rows = userService.updateInviteCode(user.getId(), newCode);
        logger.warn("Invite code update rows={}, code={}", rows, newCode);
        user.setInviteCode(newCode);
    }

    /**
     * 生成 4 位字母邀请码
     */
    private String generateInviteCode() {
        StringBuilder sb = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            int alphabetIndex = (int) Math.round(Math.random() * 25);
            boolean upperCase = Math.random() >= 0.5;
            int base = upperCase ? 'A' : 'a';
            sb.append((char) (base + alphabetIndex));
        }
        return sb.toString();
    }

}
