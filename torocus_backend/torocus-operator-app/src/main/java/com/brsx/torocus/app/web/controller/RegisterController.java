package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.constant.CommonConstants;
import com.brsx.torocus.common.constant.CUserConstant;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.resource.WebSocketResource;
import com.brsx.torocus.common.util.ImChatMsgUtil;
import com.brsx.torocus.common.util.*;
import com.brsx.torocus.dto.UserFriendDto;
import com.brsx.torocus.model.SysUser;
import com.brsx.torocus.model.User;
import com.brsx.torocus.model.UserApplyLog;
import com.brsx.torocus.service.ISmsService;
import com.brsx.torocus.service.ISysUserService;
import com.brsx.torocus.service.IUserApplyLogService;
import com.brsx.torocus.service.IUserFriendService;
import com.brsx.torocus.service.IUserService;
import org.springframework.web.socket.WebSocketSession;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

/**
 * @ClassName: RegisterController
 * @Author: yl
 * @CreateTime: 2020/7/28 0028 11:48
 * @Description: 用户注册
 */
@Api(tags = "用户注册")
@RestController
@RequestMapping("app/userReg")
public class RegisterController extends BaseController {

    @Autowired
    private IUserService userService;
    @Autowired
    private ISmsService smsService;
    @Autowired
    private ISysUserService sysUserService;
    @Autowired
    private IUserApplyLogService userApplyLogService;
    @Autowired
    private IUserFriendService userFriendService;

    /**
     * @author: yl
     * @Description:
     * @Date: 2020/7/28 0031 11:53
     */
    @ApiOperation(value = "用户注册", notes = "用户注册", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping(value = "register")
    public Object register(HttpServletRequest request,
                           @ApiParam(name = "json格式传参", value = "{\"account\":\"18888888888\",\"smsValidCode\":\"123456\",\"type\":\"类型,1手机号验证,2邮箱验证\",\"password\":\"a1234567\",\"inviteCode\"}",
                                   required = true) @RequestBody Map<String, String> map) {
        List<User> users = new ArrayList<User>();
        Date now = new Date();
        try {
            User user = new User();
            String account = map.get("account");
            String type = map.get("type");
            Map<String, Object> pMap = new HashMap<String, Object>();
            //判断是邮箱还是手机号的正则表达式
            if ("1".equals(type)) {
                if(account.startsWith("0")){
                    account = account.substring(1);
                }
                pMap.put("phone", account);
                users = userService.getByMap(pMap);
                if (users.size() > 0) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10008"));
                }
                //手机注册
                user.setSource(CUserConstant.SOURCE_PHONE_REG);
                user.setPhone(Long.valueOf(account));
            } else if ("2".equals(type)) {
                String pattern = "\\w[-\\w.+]*@([A-Za-z0-9][-A-Za-z0-9]+\\.)+[A-Za-z]{2,14}";
                boolean emailIsok = Pattern.compile(pattern).matcher(account).matches();
                if (!emailIsok) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10012"));
                }
                pMap.put("email", account);
                users = userService.getByMap(pMap);
                if (users.size() > 0) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10011"));
                }
                //邮箱注册
                user.setSource(CUserConstant.SOURCE_EMAIL_REG);
                user.setEmail(account);
            }

            String smsValidCode = map.get("smsValidCode");
            String smsValidResult = (String) smsService.validateMsgCode(account, smsValidCode, type);
            if(!ResponseCode.SUCCESS.code().equals(smsValidResult)) {
                return MsgUtil.failure(ResponseCode.getVal(smsValidResult));
            }

            String password = map.get("password");
            boolean pwdIsOk = CheckPasswordUtil.check(password);
            if (!pwdIsOk) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10013"));
            }
            //=====添加邀请码验证设置
            String inviteCode = map.get("inviteCode");
            //奖励标记
            boolean rewardFlag = false;
            if (StringUtils.isNotBlank(inviteCode)) {
                Map<String, Object> queryMap = new HashMap<String, Object>();
                queryMap.put("inviteCode", inviteCode);
                if(inviteCode.length() == 5){
                    List<SysUser> agencyList = sysUserService.getByMap(queryMap);
                    if (agencyList.isEmpty()) {
                        return MsgUtil.failure(ResponseCode.INVITE_CODE_EORR);
                    }
                    user.setAgencyId(agencyList.get(0).getId());
                    user.setRebateRate(BigDecimal.ZERO);
                }else if(inviteCode.length() == 4){
                    User inviter = userService.getByInviteCode(inviteCode);
                    if (inviter == null) {
                        return MsgUtil.failure(ResponseCode.INVITE_CODE_EORR);
                    }
                    rewardFlag = true;
                    Long agencyId = inviter.getAgencyId();
                    if(agencyId != null){
                        user.setAgencyId(agencyId);
                    }
                    user.setInviteId(inviter.getId());
                }

			}
            //=====统一默认昵称 手机号后四位
            user.setNickName(account.substring(account.length()-4, account.length()));
            
            String ipAddress = IPAddUtil.getIpAddress(request);
            String encryptPwd = AES.encrypt(password);
            user.setIsDelete(CUserConstant.IS_NOT_DELETE);
            //启用
            user.setStatus(CUserConstant.STATUS_ON);
            user.setPassword(encryptPwd);
            user.setRegIp(ipAddress);
            //生成邀请码
            String selfInviteCode = generateInviteCode();
            user.setInviteCode(selfInviteCode);
            user.setCreated(now);
            int isOk = userService.createAndReward(user,rewardFlag);
            if (isOk > 0) {
                // 추천코드로 가입된 경우 자동으로 친구추가 요청 생성
                if (user.getInviteId() != null) {
                    try {
                        Long newUserId = user.getId();
                        Long inviterId = user.getInviteId();
                        
                        // 중복 방지: 이미 친구 관계가 있는지 확인
                        Map<String, Object> friendCheckMap = new HashMap<String, Object>();
                        friendCheckMap.put("uid", newUserId);
                        friendCheckMap.put("fid", inviterId);
                        List<UserFriendDto> friendList = userFriendService.getByUidAndFid(friendCheckMap);
                        if (friendList != null && friendList.size() > 0) {
                            // 이미 친구 관계가 존재함
                            return MsgUtil.success();
                        }
                        
                        // 중복 방지: 이미 친구추가 요청이 있는지 확인
                        Map<String, Object> applyCheckMap = new HashMap<String, Object>();
                        applyCheckMap.put("userId", newUserId);
                        applyCheckMap.put("fid", inviterId);
                        List<UserApplyLog> existingApplies = userApplyLogService.getFriendApplyForByMap(applyCheckMap);
                        if (existingApplies != null && existingApplies.size() > 0) {
                            // 이미 친구추가 요청이 존재함
                            return MsgUtil.success();
                        }
                        
                        // 친구추가 요청 생성
                        UserApplyLog applyLog = new UserApplyLog();
                        applyLog.setUid(newUserId);
                        applyLog.setFid(inviterId);
                        applyLog.setType(CommonConstants.APPLY_FOR_FRIEND);
                        applyLog.setStatus(CommonConstants.APPLY_FOR_STATUS_0);
                        applyLog.setNote("");
                        applyLog.setRemark("추천코드로 가입된 사용자");
                        applyLog.setCreated(now);
                        int applyResult = userApplyLogService.create(applyLog);
                        
                        // WebSocket으로 추천인에게 알림 전송
                        if (applyResult > 0) {
                            WebSocketSession rpSession = WebSocketResource.getSessionApp(inviterId.toString());
                            if (rpSession != null) {
                                Map<String, Object> pushMap = new HashMap<String, Object>();
                                pushMap.put("msgType", CommonConstants.MESSAGE_TYPE_ADD_FRIEND);
                                WebSocketResource.sendMessage(rpSession, ImChatMsgUtil.privateMessage(pushMap));
                            }
                        }
                    } catch (Exception e) {
                        // 친구추가 요청 생성 실패해도 회원가입은 성공으로 처리
                        e.printStackTrace();
                    }
                }
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure(ResponseCode.ERROR);
    }

    /**
     * @author: yl
     * @Description:
     * @Date: 2020/7/28 0031 11:53
     */
    @ApiOperation(value = "忘记密码", notes = "忘记密码", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @PostMapping(value = "forgotpwd")
    public Object forgotPassword(HttpServletRequest request, @ApiParam(name = "json格式传参", value = "{\"account\":\"18888888888\",\"smsValidCode\":\"123456\",\"type\":\"类型,1手机号验证,2邮箱验证\",\"password\":\"a1234567\"}", required = true) @RequestBody Map<String, String> map) {
        List<User> users = new ArrayList<User>();
        try {
            String account = map.get("account");
            if (StringUtils.isBlank(account)) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10016"));
            }
            String type = map.get("type");
            String oldPassword = null;
            Long userId = null;
            Map<String, Object> pMap = new HashMap<String, Object>();
            if ("1".equals(type)) {
                if(account.startsWith("0")){
                    account = account.substring(1);
                }
                pMap.put("phone", account);
                users = userService.getByMap(pMap);
                if (users != null && users.size() > 0) {
                    User user = users.get(0);
                    oldPassword = user.getPassword();
                    userId = user.getId();
                } else {
                    return MsgUtil.failure(ResponseCode.ERROR10005);
                }
            } else if ("2".equals(type)) {
                String pattern = "\\w[-\\w.+]*@([A-Za-z0-9][-A-Za-z0-9]+\\.)+[A-Za-z]{2,14}";
                boolean emailIsok = Pattern.compile(pattern).matcher(account).matches();
                if (!emailIsok) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10012"));
                }
                pMap.put("email", account);
                users = userService.getByMap(pMap);
                if (users != null && users.size() > 0) {
                    User user = users.get(0);
                    oldPassword = user.getPassword();
                    userId = user.getId();
                } else {
                    return MsgUtil.failure(ResponseCode.ERROR10010);
                }
            }

            //验证验证码
            String smsValidCode = map.get("smsValidCode");
            String smsValidResult = (String) smsService.validateMsgCode(account, smsValidCode, type);
            if(!ResponseCode.SUCCESS.code().equals(smsValidResult)) {
                return MsgUtil.failure(ResponseCode.getVal(smsValidResult));
            }

            String password = map.get("password");
            boolean pwdIsOk = CheckPasswordUtil.check(password);
            if (!pwdIsOk) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10013"));
            }
            String encryptPwd = AES.encrypt(password);
            if (oldPassword != null && oldPassword.equals(encryptPwd)) {
                return MsgUtil.failure(ResponseCode.ERROR10007);
            }
            if (userId != null) {
                User modify = new User();
                modify.setId(userId);
                modify.setPassword(encryptPwd);
                modify.setModifyed(new Date());
                int isOk = userService.update(modify);
                if (isOk > 0) {
                    return MsgUtil.success();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure(ResponseCode.ERROR);
    }

    /**
     * 生成邀请码
     * @return
     */
    public String generateInviteCode() {
        StringBuilder sb = new StringBuilder(4);
        User user = null;
        do {
            sb.delete(0, sb.length());
            for (int x = 0; x < 4; x++) {
                int i = (int) Math.round(Math.random() * 25);
                int random = (int) (Math.random() * 10);
                int j;
                if(random >= 5) {
                    j = (int) 'A' + i;
                }else {
                    j = (int) 'a' + i;
                }
                char c = (char) j;
                sb.append(c);
            }
            user = userService.getByInviteCode(sb.toString());
        }while(user != null);
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        // nKWXPvBeMILOIjGzOIRLSA==
            System.out.println(AES.encrypt("12345678"));
    }

}
