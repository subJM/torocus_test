package com.brsx.torocus.common.util.sms;

import com.brsx.torocus.common.util.AppUtil;
import com.github.qcloudsms.SmsMultiSenderResult;
import com.github.qcloudsms.SmsSingleSenderResult;
import com.github.qcloudsms.httpclient.HTTPException;
import org.json.JSONException;
import org.springframework.util.StringUtils;

import java.io.IOException;

/**
 * 短信发送工具类
 *
 * @author Administrator
 */
public class SmsUtil {

    public static final String SMS_SEND_OK = "0";


    /**
     * 指定模版发送单条短信
     *
     * @param phone      手机号：必填
     * @param smsSign    签名：非必填,可以传null,传null的时候取默认签名
     * @param templateId 模版id：必填
     * @param params     参数：必填
     * @return
     */
    public static String sendSingleSms(String phone,
                                       String smsSign,
                                       int templateId,
                                       String[] params) {

        TencentSmsSender sender = AppUtil.getBean(TencentSmsSender.class);
        TencentSmsConfig config = AppUtil.getBean(TencentSmsConfig.class);
        //TencentSmsTempConfig tempConfig = AppUtil.getBean(TencentSmsTempConfig.class);

        String sign = smsSign;
        if (StringUtils.isEmpty(sign)) {
            sign = config.getDefaultSign();
        }

        try {
            SmsSingleSenderResult result = sender.singSender.sendWithParam(config.getNationcode(), phone, templateId, params, sign, "", "");
            return result.toString();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (HTTPException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 指定模版群发短信
     *
     * @param phones     手机号：必填
     * @param smsSign    签名：非必填,可以传null,传null的时候取默认签名
     * @param templateId 模版id：必填
     * @param params     参数：必填
     * @return
     */
    public static String sendMulSms(String[] phones,
                                    String smsSign,
                                    int templateId,
                                    String[] params) {

        TencentSmsSender sender = AppUtil.getBean(TencentSmsSender.class);
        TencentSmsConfig config = AppUtil.getBean(TencentSmsConfig.class);
        //TencentSmsTempConfig tempConfig = AppUtil.getBean(TencentSmsTempConfig.class);

        String sign = smsSign;
        if (StringUtils.isEmpty(sign)) {
            sign = config.getDefaultSign();
        }

        try {
            SmsMultiSenderResult result = sender.mulSender.sendWithParam(config.getNationcode(), phones, templateId, params, sign, "", "");
            return result.toString();
        } catch (JSONException e) {
            e.printStackTrace();
        } catch (HTTPException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
    }

}
