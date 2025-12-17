package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.resource.AppSessionResource;
import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.IPAddUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserDeviceToken;
import com.brsx.torocus.model.UserLoginLog;
import com.brsx.torocus.service.ISmsService;
import com.brsx.torocus.service.IUserPushLogService;
import com.brsx.torocus.service.IUserDeviceTokenService;
import com.brsx.torocus.service.IUserService;
import com.brsx.torocus.service.IUserWalletService;
import com.brsx.torocus.service.UserLoginLogService;
import com.brsx.torocus.task.SendPushTask;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * @ClassName: LoginController
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 10:21
 * @Description:
 */
@Api(tags = "用户登录/登出")
@RestController
@RequestMapping("app/user")
public class LoginController extends BaseController {
    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
    
    @Autowired
    private IUserService userService;
    @Autowired
    private UserLoginLogService userLoginLogService;
    @Autowired
    private ISmsService smsService;
    @Autowired
    private ThreadPoolTaskScheduler threadPoolTaskScheduler;
    @Autowired
    private IUserPushLogService userPushLogService;
    @Autowired
    private IUserWalletService userWalletService;
    @Autowired
    private IUserDeviceTokenService userDeviceTokenService;

    /**
     * @author: yl
     * @Description: 手机号/邮箱密码登录
     * @Date: 2020/7/28 0028 11:44
     */
    @ApiOperation(value = "手机号/邮箱密码登录", notes = "手机号/邮箱密码登录", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = User.class)
    })
    @ResponseBody
    @PostMapping(value = "login")
    public Object login(@ApiParam(name = "account", value = "手机号/邮箱", required = true) @RequestParam String account,
                        @ApiParam(name = "password", value = "密码", required = true) @RequestParam String password,
                        @ApiParam(name = "type", value = "类型,1手机号验证,2邮箱验证", required = true) @RequestParam String type,
                        HttpServletRequest request) {

        Date now = new Date();
        User user = null;
        //登录日志
        UserLoginLog userLoginLog = null;
        boolean gotoFinal = false;
        List<User> userList = new ArrayList<User>();
        try {
        	if (account.startsWith("0")) {
        		account = account.replaceFirst("0", "");
			}
            Map<String, Object> pMap = new HashMap<>();
            if ("1".equals(type)) {//手机登录
                // phone을 문자열로 전달 (CAST로 처리)
                String phoneStr = account.trim();
                logger.info("로그인 시도 - phone: {}, type: {}", phoneStr, type);
                pMap.put("phone", phoneStr);
                pMap.put("isDelete", 0); // 삭제되지 않은 유저만
                userList = userService.getByMap(pMap);
                logger.info("유저 검색 결과 - phone: {}, 결과 수: {}", phoneStr, userList.size());
                if (userList.size() == 0) {
                    //账号未注册
                    logger.warn("유저를 찾을 수 없음 - phone: {}", phoneStr);
                    return MsgUtil.failure(ResponseCode.ERROR10005);
                }
            } else if ("2".equals(type)) {//邮箱登录
                pMap.put("email", account.trim());
                userList = userService.getByMap(pMap);
                if (userList.size() == 0) {
                    //账号未注册
                    return MsgUtil.failure(ResponseCode.ERROR10010);
                }
            }
            user = userList.get(0);
            String aesPassword = AES.encrypt(password);
            userLoginLog = new UserLoginLog();
            String ipAddress = IPAddUtil.getIpAddress(request);
            userLoginLog.setIp(ipAddress);
            userLoginLog.setCreated(now);
            userLoginLog.setTryPwd(aesPassword);
            String userAgent = request.getHeader("user-agent");
            userLoginLog.setBrowser(userAgent);
            userLoginLog.setUid(user.getId());
            if (!aesPassword.equals(user.getPassword())) {
                userLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_FAILD);
                userLoginLog.setRemark(ResponseCode.ERROR10002.value());
                gotoFinal = true;
                return MsgUtil.failure(ResponseCode.ERROR10002);
            } else {
                if (user.getStatus() != null && user.getStatus() == 0) {
                    userLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_FAILD);
                    userLoginLog.setRemark(ResponseCode.ACCOUNT_LOCKED.value());
                    gotoFinal = true;
                    return MsgUtil.failure(ResponseCode.ACCOUNT_LOCKED);
                }
                Map<String, Object> userInfo = new HashMap<>();
                String sessionId = UUID.randomUUID().toString().replace("-", "");
                userInfo.put("sessionId", sessionId);
                userInfo.put("userId", user.getId());
                userInfo.put("user", user);
                Calendar expire = Calendar.getInstance();
                expire.add(Calendar.HOUR_OF_DAY, 24);
                userInfo.put("expire", expire.getTime());
                //清理用户的登陆信息,防止用户多个app登陆同一账号
                AppSessionResource.removeSessionByUserId(user.getId().toString());
                //存储用户
                AppSessionResource.putSession(sessionId, userInfo);
                user.setLastLoginIp(ipAddress);
                user.setLastLoginTime(now);
                user.setModifyed(now);
                userService.update(user);
                userLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_SUCCESS);
                userLoginLog.setRemark(ResponseCode.ACCOUNT_LOGIN_SUCCESS.value());
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("id", user.getId());
                jsonMap.put("sessionId", sessionId);
                jsonMap.put("nickName", user.getNickName());
                gotoFinal = true;
                
                //**************************临时添加逻辑***更换币种  初始化钱包
                userWalletService.initWalletByUid(user.getId());
                
                return MsgUtil.success(jsonMap);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        } finally {
            try {
                if (userLoginLog != null && gotoFinal) {
                    userLoginLogService.create(userLoginLog);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @ApiOperation(value = "上传设备推送令牌", notes = "保存或更新当前登录用户的设备令牌", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功")
    })
    @ResponseBody
    @PostMapping(value = "device/token")
    public Object uploadDeviceToken(@ApiParam(name = "deviceToken", value = "设备令牌", required = true) @RequestParam String deviceToken,
                                    @ApiParam(name = "platform", value = "平台", required = false) @RequestParam(required = false, defaultValue = "android") String platform) {
        try {
            Long uid = this.getCurrentUserIdApp();
            if (uid == null) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }
            UserDeviceToken udt = new UserDeviceToken();
            udt.setUid(uid);
            udt.setPlatform(platform);
            udt.setToken(deviceToken);
            userDeviceTokenService.upsert(udt);
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }

    /**
     * @author: yl
     * @Description: APP验证码登录
     * @Date: 2020/7/28 0031 10:52
     */
    @ApiOperation(value = "APP验证码登录", notes = "APP验证码登录", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = User.class)
    })
    @ResponseBody
    @PostMapping(value = "loginBySms")
    public Object loginBySms(@ApiParam(name = "account", value = "手机号/邮箱", required = true) @RequestParam String account,
                             @ApiParam(name = "smsCode", value = "验证码", required = true) @RequestParam String smsCode,
                             @ApiParam(name = "type", value = "类型,1手机号验证,2邮箱验证", required = true) @RequestParam String type,
                             HttpServletRequest request) {
        Date now = new Date();
        List<User> userList = new ArrayList<User>();
        //登录日志
        UserLoginLog userLoginLog = new UserLoginLog();
        User user = null;
        String smsValidResult = null;
        boolean gotoFinal = false;
        try {
            Map<String, Object> pMap = new HashMap<>();
            if ("1".equals(type)) {
                if(account.startsWith("0")){
                    account = account.substring(1);
                }
                pMap.put("phone", account.trim());
                userList = userService.getByMap(pMap);
                if (userList.size() == 0) {
                    //账号未注册
                    return MsgUtil.failure(ResponseCode.ERROR10005);
                }
                user = userList.get(0);
                userLoginLog.setTryPwd("短信验证码登录");
                //验证短信验证码
                smsValidResult = (String) smsService.validateMsgCode(account, smsCode, type);
            } else if ("2".equals(type)) {
                pMap.put("email", account.trim());
                userList = userService.getByMap(pMap);
                if (userList.size() == 0) {
                    //账号未注册
                    return MsgUtil.failure(ResponseCode.ERROR10010);
                }
                user = userList.get(0);
                userLoginLog.setTryPwd("邮箱验证码登录");
                //验证邮箱验证码
                smsValidResult = (String) smsService.validateMsgCode(account, smsCode, type);

            }
            if (!ResponseCode.SUCCESS.code().equals(smsValidResult)) {
                return MsgUtil.failure(ResponseCode.getVal(smsValidResult));
            }
            userLoginLog.setUid(user.getId());
            userLoginLog = new UserLoginLog();
            String ipAddress = IPAddUtil.getIpAddress(request);
            userLoginLog.setIp(ipAddress);
            userLoginLog.setCreated(now);
            String userAgent = request.getHeader("user-agent");
            userLoginLog.setBrowser(userAgent);
            if (user.getStatus() != null && user.getStatus() == 0) {
                userLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_FAILD);
                userLoginLog.setRemark(I18nMessageUtil.getI18nMsg("account_locked"));
                userLoginLog.setChannelType(1);
                gotoFinal = true;
                return MsgUtil.failure(ResponseCode.ACCOUNT_LOCKED);
            }
            Map<String, Object> userInfo = new HashMap<>();
            String sessionId = UUID.randomUUID().toString().replace("-", "");
            userInfo.put("sessionId", sessionId);
            userInfo.put("userId", user.getId());
            userInfo.put("user", user);
            Calendar expire = Calendar.getInstance();
            expire.add(Calendar.HOUR_OF_DAY, 24);
            userInfo.put("expire", expire.getTime());
            //清理用户的登陆信息,防止用户多个app登陆同一账号
            AppSessionResource.removeSessionByUserId(user.getId().toString());
            //存储用户
            AppSessionResource.putSession(sessionId, userInfo);
            user.setLastLoginIp(ipAddress);
            user.setLastLoginTime(now);
            user.setModifyed(now);
            userService.update(user);
            userLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_SUCCESS);
            userLoginLog.setRemark(I18nMessageUtil.getI18nMsg("account_login_success"));
            userLoginLog.setChannelType(1);
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("id", user.getId());
            jsonMap.put("sessionId", sessionId);
            jsonMap.put("nickName", user.getNickName());
            gotoFinal = true;
            return MsgUtil.success(jsonMap);
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        } finally {
            try {
                if (userLoginLog != null && gotoFinal) {
                    userLoginLogService.create(userLoginLog);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * @author: yl
     * @Description: APP登出
     * @Date: 2020/7/28 0031 10:52
     */
    @ApiOperation(value = "APP登出", notes = "APP登出", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = MsgUtil.class)
    })
    @ResponseBody
    @GetMapping(value = "logout")
    public Object logout(HttpServletRequest request) {
        try {
            String sessionId = request.getHeader(CommonConstants.GLOBAL_SESSION_ID);
            if (StringUtils.isEmpty(sessionId)) {
                sessionId = request.getParameter(CommonConstants.GLOBAL_SESSION_ID);
            }
            if (StringUtils.isNotEmpty(sessionId)) {
                AppSessionResource.removeSession(sessionId);
                AppSessionResource.clearTimeOutSession();
            }
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }


}
