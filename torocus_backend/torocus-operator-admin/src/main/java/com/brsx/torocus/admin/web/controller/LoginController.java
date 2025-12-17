package com.brsx.torocus.admin.web.controller;

import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.enums.SysUserEnum;
import com.brsx.torocus.common.resource.PcSessionResource;
import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.IPAddUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.SysUserLoginLog;
import com.brsx.torocus.service.ISysUserLoginLogService;
import com.brsx.torocus.service.ISysUserService;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @ClassName: LoginController
 * @Author: yl
 * @CreateTime: 2020/7/30 0030 9:48
 * @Description: 后台登录
 */
@Api(tags = "用户登录/登出")
@Controller(value = "adminLoginController")
@RequestMapping("admin")
public class LoginController {
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private ISysUserLoginLogService sysUserLoginLogService;

    /**
     * @author: yl
     * @Description: WEB账号密码登录
     * @Date: 2020/7/30 0030 13:06
     */
    @ApiOperation(value = "WEB账号密码登录", notes = "WEB账号密码登录", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = SysUser.class)
    })
    @ResponseBody
    @PostMapping(value = "login")
    public Object login(@ApiParam(name = "account", value = "账号", required = true) @RequestParam String account,
                        @ApiParam(name = "password", value = "密码", required = true) @RequestParam String password,
                        HttpServletRequest request) {
        Date now = new Date();
        SysUserLoginLog sysUserLoginLog = null;
        boolean gotoFinal = false;
        try {
            Map<String, Object> pMap = new HashMap<>();
            pMap.put("account", account.trim());
            //pMap.put("status", SysUserEnum.STATUS_PASS.code());
            List<SysUser> sysUserList = sysUserService.getByMap(pMap);
            if (sysUserList.isEmpty()) {
                //账号未注册
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10005"));
            }
            
            SysUser user = sysUserList.get(0);
            
            if (!SysUserEnum.STATUS_PASS.code().equals(user.getStatus())) {
            	//账号未注册
                return MsgUtil.failure(ResponseCode.ACCOUNT_LOCKED);
			}
            
            String aesPassword = AES.encrypt(password);
            String ipAddress = IPAddUtil.getIpAddress(request);
            String userAgent = request.getHeader("user-agent");
            sysUserLoginLog = new SysUserLoginLog();
            sysUserLoginLog.setIp(ipAddress);
            sysUserLoginLog.setTryPwd(aesPassword);
            sysUserLoginLog.setCreated(now);
            sysUserLoginLog.setBrowser(userAgent);
            sysUserLoginLog.setUid(user.getId());
            sysUserLoginLog.setNickName(user.getNickName());
            if (!aesPassword.equals(user.getPassword())) {
                sysUserLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_FAILD);
                sysUserLoginLog.setRemark(ResponseCode.ERROR10002.value());
                gotoFinal = true;
                return MsgUtil.failure(ResponseCode.ERROR10002);
            } else {
                if (user.getStatus() != null && user.getStatus() == 0) {
                    sysUserLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_FAILD);
                    sysUserLoginLog.setRemark(ResponseCode.ACCOUNT_LOCKED.value());
                    gotoFinal = true;
                    return MsgUtil.failure(ResponseCode.ACCOUNT_LOCKED);
                }
                Map<String, Object> userInfo = new HashMap<>();
                String sessionId = UUID.randomUUID().toString().replace("-", "");
                userInfo.put("sessionId", sessionId);
                userInfo.put("userId", user.getId());
                userInfo.put("user", user);
                userInfo.put("type", user.getType());
                Calendar expire = Calendar.getInstance();
                expire.add(Calendar.HOUR_OF_DAY, 4);
                userInfo.put("expire", expire.getTime());
                //清理用户的登陆信息,防止用户多个app登陆同一账号
                PcSessionResource.removeSessionByUserId(user.getId().toString());
                //存储用户
                PcSessionResource.putSession(sessionId, userInfo);
                user.setLastLoginIp(ipAddress);
                user.setLastLoginTime(now);
                user.setModifyed(now);
                sysUserService.update(user);
                sysUserLoginLog.setIsSuccess(CommonConstants.USER_LOGIN_STATUS_FAILD);
                sysUserLoginLog.setRemark(ResponseCode.ACCOUNT_LOGIN_SUCCESS.value());
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("id", user.getId());
                jsonMap.put("account", user.getAccount());
                jsonMap.put("nickName", user.getNickName());
                jsonMap.put("sessionId", sessionId);
                jsonMap.put("type", user.getType());

                gotoFinal = true;
                return MsgUtil.success(jsonMap);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (sysUserLoginLog != null && gotoFinal) {
                    sysUserLoginLogService.create(sysUserLoginLog);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return MsgUtil.failure();
    }

    /**
     * @author: yl
     * @Description: 登出
     * @Date: 2020/7/30 0030 13:06
     */
    @ApiOperation(value = "WEB登出", notes = "WEB登出", httpMethod = "GET")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = MsgUtil.class)
    })
    @ResponseBody
    @RequestMapping(value = "logout", method = RequestMethod.GET)
    public Object logout(HttpServletRequest request) {
        try {
            String sessionId = request.getHeader(CommonConstants.GLOBAL_SESSION_ID);
            if (StringUtils.isEmpty(sessionId)) {
                sessionId = request.getParameter(CommonConstants.GLOBAL_SESSION_ID);
            }
            if (StringUtils.isNotEmpty(sessionId)) {
                PcSessionResource.removeSession(sessionId);
                PcSessionResource.clearTimeOutSession();
            }
            return MsgUtil.success();
        } catch (Exception e) {
            e.printStackTrace();
            return MsgUtil.failure();
        }
    }
}
