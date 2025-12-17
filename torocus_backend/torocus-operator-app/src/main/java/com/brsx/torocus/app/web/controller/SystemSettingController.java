package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.app.web.BaseController;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.AES;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.model.User;
import com.brsx.torocus.service.IUserService;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.regex.Pattern;

/**
 * @ClassName: SystemSettingController
 * @Author: yl
 * @CreateTime: 2020/7/31 0031 14:41
 * @Description: 系统设置
 */
@Api(tags = "系统设置")
@RestController
@RequestMapping("system")
public class SystemSettingController extends BaseController {

    @Autowired
    private IUserService userService;

    /**
     * @author: yl
     * @Description: 通过原密码修改密码
     * @Date: 2020/7/31 0031 14:57
     */
    @ApiOperation(value = "通过原密码修改密码", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "modify/cypher", method = RequestMethod.POST)
    public Object modifyPwd(@ApiParam(name = "oldPwd", value = "旧密码", required = true) @RequestParam String oldPwd,
                            @ApiParam(name = "newPwd", value = "新密码", required = true) @RequestParam String newPwd) {
        try {
            Long uid = this.getCurrentUserIdApp();
            if (null == uid) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }
            User user = userService.getById(uid.toString());
            String aesPassword = null;
            if (!"".equals(oldPwd)) {
                aesPassword = AES.encrypt(oldPwd);
            }
            if (!aesPassword.equals(user.getPassword())) {
                return MsgUtil.failure(ResponseCode.ERROR10004);
            }
            if (!"".equals(newPwd)) {
                boolean pwdIsOk = Pattern.compile("(?![0-9]+$)(?![a-zA-Z]+$)[0-9A-Za-z]{8,16}").matcher(newPwd).matches();
                if (!pwdIsOk) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("pwdFormatWrong"));
                } else {
                    user.setPassword(AES.encrypt(newPwd));
                    user.setModifyed(new Date());
                    userService.update(user);
                    return MsgUtil.success();
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure();
    }

    /**
     * @author: yl
     * @Description: 修改支付密码
     * @Date: 2020/7/31 0031 14:57
     */
    @ApiOperation(value = "修改支付密码", httpMethod = "POST")
    @ApiResponses({
            @ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
    })
    @ResponseBody
    @RequestMapping(value = "modify/pay/cypher", method = RequestMethod.POST)
    public Object modifyTwoPwd(@ApiParam(name = "oldPwd", value = "旧密码(修改时必填)", required = false) @RequestParam(required = false) String oldPwd,
                               @ApiParam(name = "newPwd", value = "新密码", required = true) @RequestParam String newPwd) {
        try {
            Long uid = this.getCurrentUserIdApp();
            if (null == uid) {
                return MsgUtil.failure(ResponseCode.TIMEOUT);
            }
            User user = userService.getById(uid.toString());

            if (StringUtils.isNotBlank(oldPwd)) {
                String aesPassword = AES.encrypt(oldPwd);
                if (!aesPassword.equals(user.getPayPassword())) {
                    return MsgUtil.failure(ResponseCode.ERROR10004);
                }
            }
            if (StringUtils.isNotBlank(newPwd)) {
                boolean pwdIsOk = Pattern.compile("\\d{6}").matcher(newPwd).matches();
                if (!pwdIsOk) {
                    return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10013"));
                }
            } else {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("error10014"));
            }
            User params = new User();
            params.setId(user.getId());
            params.setPayPassword(AES.encrypt(newPwd));
            params.setModifyed(new Date());
            int r = userService.update(params);
            if (r > 0) {
                return MsgUtil.success();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return MsgUtil.failure(ResponseCode.ERROR);
    }
}
