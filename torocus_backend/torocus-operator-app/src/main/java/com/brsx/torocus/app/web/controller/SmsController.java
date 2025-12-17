package com.brsx.torocus.app.web.controller;

import com.brsx.torocus.common.response.ResultMsg;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.service.IEmailService;
import com.brsx.torocus.service.ISmsService;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Api(tags = "短信/이메일 인증")
@RestController
@RequestMapping("app/sms")
public class SmsController {

	@Autowired
	private ISmsService smsService;
	
	@Autowired
	private IEmailService emailService;

	/**
	 * 发送国际短信
	 * @param phoneNum
	 * @return
	 */
	@ApiOperation(value = "发送国际短信", notes = "发送国际短信", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "请求成功", response = ResultMsg.class)
	})
	@RequestMapping(value = "sendMsg",method = RequestMethod.GET)
	public Object sendMessage(@ApiParam(name = "phoneNum", value = "手机号", required = true) @RequestParam String phoneNum,
							  @ApiParam(name = "areaCode", value = "国家代码", required = true) @RequestParam String areaCode) {
		try {
			return smsService.sendSmgCode(phoneNum,areaCode);
		} catch (Exception e) {
			return MsgUtil.failure();
		}
	}

	/**
	 * 이메일로 인증코드 발송
	 * @param email 이메일 주소
	 * @return 발송 결과
	 */
	@ApiOperation(value = "이메일 인증코드 발송", notes = "이메일로 인증코드를 발송합니다", httpMethod = "GET")
	@ApiResponses({
			@ApiResponse(code = 200, message = "요청 성공", response = ResultMsg.class)
	})
	@RequestMapping(value = "sendEmailCode", method = RequestMethod.GET)
	public Object sendEmailCode(@ApiParam(name = "email", value = "이메일 주소", required = true) @RequestParam String email) {
		try {
			return emailService.sendEmailCode(email);
		} catch (Exception e) {
			return MsgUtil.failure();
		}
	}

	/**
	 * 查询手机发送验证码状态
	 * @return
	 */
	@RequestMapping(value = "findMsgCodeInfo",method = RequestMethod.GET)
	public Object findMsgCodeInfo(@RequestParam String phoneNum){
		try {
			return smsService.findMsgCodeInfo(phoneNum);
		} catch (Exception e) {
			return MsgUtil.failure();
		}

	}

}
