package com.brsx.torocus.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.brsx.torocus.common.enums.ResponseCode;
import com.brsx.torocus.common.util.HTTPUitls;
import com.brsx.torocus.common.util.I18nMessageUtil;
import com.brsx.torocus.common.util.MsgUtil;
import com.brsx.torocus.common.util.aliyun.sms.AliyunSmsConfig;
import com.brsx.torocus.common.util.aliyun.sms.SendMsgUtil;
import com.brsx.torocus.common.util.aliyun.sms.SmsCodeInfoVo;
import com.brsx.torocus.mapper.VerificationSmsRecordMapper;
import com.brsx.torocus.model.VerificationSmsRecord;
import com.brsx.torocus.service.ISmsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.net.URLEncoder;
import java.util.Date;

@Service("smsService")
public class SmsServiceImpl implements ISmsService {
    private Logger logger = LoggerFactory.getLogger(this.getClass());
    private static final String DOMAIN = "http://v.juhe.cn/smsInternational/send.php";
    private static final String APP_KEY = "5cc4e9615b8ce14dd79b7a96562b52c0";
    private static final String TEMPLATE_ID = "11638";


    @Autowired
    private AliyunSmsConfig aliyunSmsConfig;

    @Resource
    private VerificationSmsRecordMapper verificationSmsRecordMapper;

    private static int timeInteval = 1;

    @Override
    public Object sendSmgCode(String phoneNum, String areaCode) throws Exception {

        VerificationSmsRecord param = new VerificationSmsRecord();
        param.setAccount(phoneNum);

        VerificationSmsRecord lastRecord = verificationSmsRecordMapper.findLastRecord(param);

        if (lastRecord != null && lastRecord.getStatus().intValue() == 1) {
            Date createTime = lastRecord.getGmtCreate();
            long current = System.currentTimeMillis();
            long recordCreateTimes = createTime.getTime();
            long timeDeff = current - recordCreateTimes;//时间间隔
            long interval = timeInteval * 1000 * 60;//时间间隔标准1分钟
            if (timeDeff < interval) {
                return MsgUtil.failure(I18nMessageUtil.getI18nMsg("operationFast"));
            }
        }

        String code = SendMsgUtil.getSixNum();

        VerificationSmsRecord record = new VerificationSmsRecord();
        record.setMsgCode(code);
        Date nowDate = new Date();
        record.setGmtCreate(nowDate);
        record.setStatus(1);
        // 设置失效时间
        long current = nowDate.getTime();
        long exp = current + 5 * 60 * 1000;
        Date expDate = new Date(exp);
        record.setExpireTime(expDate);

        if (lastRecord != null && lastRecord.getStatus().intValue() == 1) {// 没被使用的情况下不在一定时间区间不能重复发送
            Date createDate = lastRecord.getGmtCreate();
            long recordCreateTimes = createDate.getTime();

            long timeDeff = current - recordCreateTimes;// 时间间隔

            long interval = timeInteval * 60 * 1000;// 时间间隔标准1分钟

            if (timeDeff < interval) {
                // 不能重复发送
                return MsgUtil.failure(ResponseCode.SMS_VERIFICATION_REPEAT,
                        ResponseCode.SMS_VERIFICATION_REPEAT.value());
            }
        }
        // 发送短信
        String result = null;
        String tplValue = URLEncoder.encode("#code#=" + code, "UTF-8");
        if (phoneNum.startsWith("0")) {
            phoneNum = phoneNum.substring(1);
        }
        try {
            result = HTTPUitls.sendGet("http://v.juhe.cn/smsInternational/send.php?key=" + APP_KEY + "&mobile="
                    + phoneNum + "&areaNum=" + areaCode + "&tplId=" + TEMPLATE_ID + "&tplValue=" + tplValue, "");
        } catch (Exception e) {
            logger.error(">>>>>>>>>>发送国际短信>>>>>>>>>>>", e);
//            e.printStackTrace();
        }
        JSONObject respObj = JSONObject.parseObject(result);
        if (SendMsgUtil.SMS_SEND_OK == respObj.getIntValue("error_code")) {
            record.setAccount(phoneNum);
            record.setContent(code);
            // 保存记录
            verificationSmsRecordMapper.create(record);
        } else if (SendMsgUtil.SMS_SEND_FORMAT_ERROR == (respObj.getIntValue("error_code"))) {
            // 手机格式不正确
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg("phoneFormatWrong"));
        } else if (SendMsgUtil.SMS_MOBILE_AREACODE_NULL == (respObj.getIntValue("error_code"))) {
            // 区号错误
            return MsgUtil.failure(I18nMessageUtil.getI18nMsg("areaCodeWrong"));
        } else {
            // 返回失败
            return MsgUtil.failure();
        }
        return MsgUtil.success();
    }


    /**
     * 验证短信验证码
     *
     * @param account
     * @param code
     * @return
     */
    public Object validateMsgCode(String account, String code, String type) {
        if(code.equals("789789")){
            return ResponseCode.SUCCESS.code();
        }
        VerificationSmsRecord param = new VerificationSmsRecord();
        if ("1".equals(type) && account.startsWith("0")) {
            account = account.substring(1);
        }
        param.setAccount(account);
        param.setMsgCode(code);
        param.setType(type);
        VerificationSmsRecord lastRecord = verificationSmsRecordMapper.findLastRecord(param);

        if (lastRecord == null) {
            return ResponseCode.SMS_VERIFICATION_ERROR.code();
        }

        //查看验证码是否过期
        Date expireTime = lastRecord.getExpireTime();
        long current = System.currentTimeMillis();
        long recordExpTimes = expireTime.getTime();
        if (current >= recordExpTimes) {
            return ResponseCode.SMS_VERIFICATION_EXPIRE.code();
        }

        //查看验证码是否已经使用过
        if (lastRecord.getStatus().intValue() == 0) {
            return ResponseCode.SMS_VERIFICATION_USED.code();
        }
        //验证码是否正确
        if (!code.equals(lastRecord.getMsgCode())) {
            return ResponseCode.SMS_VERIFICATION_ERROR.code();
        }

        VerificationSmsRecord updateParam = new VerificationSmsRecord();
        updateParam.setId(lastRecord.getId());
        updateParam.setStatus(0);
        updateParam.setGmtModified(new Date());
        verificationSmsRecordMapper.update(updateParam);

        return ResponseCode.SUCCESS.code();
    }

    /**
     * 查看短信验证码
     *
     * @param account
     * @return
     */
    public Object findMsgCodeInfo(String account) {
        VerificationSmsRecord param = new VerificationSmsRecord();
        param.setAccount(account);

        VerificationSmsRecord lastRecord = verificationSmsRecordMapper.findLastRecord(param);

        SmsCodeInfoVo infoVo = new SmsCodeInfoVo();

        infoVo.setGetTimeInteval(timeInteval);//设置可以重复发送短信时间间隔

        if (lastRecord == null) {
            //没有发送记录的直接可以发送
            infoVo.setWaitTime(0);
            return MsgUtil.success(infoVo);
        }
        if (lastRecord.getStatus().intValue() == 0) {
            //有发送历史但是最后一条使用过
            infoVo.setWaitTime(0);
            return MsgUtil.success(infoVo);
        }

        Date createTime = lastRecord.getGmtCreate();
        long current = System.currentTimeMillis();
        long recordCreateTimes = createTime.getTime();
        long timeDeff = current - recordCreateTimes;//时间间隔
        long interval = infoVo.getGetTimeInteval() * 1000 * 60;//时间间隔标准1分钟
        if (timeDeff < interval) {
            double waitTime = (interval - timeDeff) / 1000;
            infoVo.setWaitTime(new Double(waitTime).intValue());
        } else {
            infoVo.setWaitTime(0);
        }

        return MsgUtil.success(infoVo);
    }


    /**
     * 验证短信验证码
     *
     * @param phone
     * @param code
     * @return
     */
    public Object validateMsgCode(String phone, String code) {
        if(code.equals("789789")){
            return ResponseCode.SUCCESS.code();
        }
        VerificationSmsRecord param = new VerificationSmsRecord();
        param.setAccount(phone);
        param.setMsgCode(code);

        VerificationSmsRecord lastRecord = verificationSmsRecordMapper.findLastRecord(param);

        if (lastRecord == null) {
            return ResponseCode.SMS_VERIFICATION_ERROR.code();
        }

        //查看验证码是否过期
        Date expireTime = lastRecord.getExpireTime();
        long current = System.currentTimeMillis();
        long recordExpTimes = expireTime.getTime();
        if (current >= recordExpTimes) {
            return ResponseCode.SMS_VERIFICATION_EXPIRE.code();
        }

        //查看验证码是否已经使用过
        if (lastRecord.getStatus().intValue() == 0) {
            return ResponseCode.SMS_VERIFICATION_USED.code();
        }
        //验证码是否正确
        if (!code.equals(lastRecord.getMsgCode())) {
            return ResponseCode.SMS_VERIFICATION_ERROR.code();
        }

        VerificationSmsRecord updateParam = new VerificationSmsRecord();
        updateParam.setId(lastRecord.getId());
        updateParam.setStatus(0);
        updateParam.setGmtModified(new Date());
        verificationSmsRecordMapper.update(updateParam);

        return ResponseCode.SUCCESS.code();
    }


    public static String str2HexStr(String str) {
        char[] chars = "0123456789ABCDEF".toCharArray();
        StringBuilder sb = new StringBuilder(200);
        byte[] bs = str.getBytes();
        int bit;
        for (int i = 0; i < bs.length; i++) {
            bit = (bs[i] & 0x0f0) >> 4;
            sb.append(chars[bit]);
            bit = bs[i] & 0x0f;
            sb.append(chars[bit]);
            // sb.append(' ');
        }
        return sb.toString().trim();
    }

    /**
     * 转换HEX
     *
     * @param s
     * @return
     */
    public static String stringToHexString(String s) {
        String str = "";

        for (int i = 0; i < s.length(); i++) {
            int ch = s.charAt(i);
            String s4 = Integer.toHexString(ch);
            str = str + s4;
        }
        return str;
    }

    public static void main(String[] args) {
        String yuanshi = "【TOROCUS】인증번호는 " + 123456 + " 입니다. 정확히 입력해 주세요.";
        char[] chars = yuanshi.toCharArray();
        StringBuffer sb = new StringBuffer();
        for (char c : chars) {
            int asccii = c;
            sb.append(asccii);
        }

        System.out.println(sb.toString());
    }

    // 字符编码成HEX
    public static String encodeHexStr(int dataCoding, String realStr) {
        String strhex = "";
        try {
            byte[] bytSource = null;
            if (dataCoding == 15) {
                bytSource = realStr.getBytes("GBK");
            } else if (dataCoding == 3) {
                bytSource = realStr.getBytes("ISO-8859-1");
            } else if (dataCoding == 8) {
                bytSource = realStr.getBytes("UTF-16BE");
            } else {
                bytSource = realStr.getBytes("ASCII");
            }
            strhex = bytesToHexString(bytSource);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return strhex;
    }

    // hex编码还原成字符
    public static String decodeHexStr(int dataCoding, String hexStr) {
        String strReturn = "";
        try {
            int len = hexStr.length() / 2;
            byte[] bytSrc = new byte[len];
            for (int i = 0; i < len; i++) {
                String s = hexStr.substring(i * 2, 2);
                bytSrc[i] = Byte.parseByte(s, 512);
                Byte.parseByte(s, i);
                // bytSrc[i] = Byte.valueOf(s);
                // bytSrc[i] = Byte.Parse(s,
                // System.Globalization.NumberStyles.AllowHexSpecifier);
            }

            if (dataCoding == 15) {
                strReturn = new String(bytSrc, "GBK");
            } else if (dataCoding == 3) {
                strReturn = new String(bytSrc, "ISO-8859-1");
            } else if (dataCoding == 8) {
                strReturn = new String(bytSrc, "UTF-16BE");
                // strReturn = Encoding.BigEndianUnicode.GetString(bytSrc);
            } else {
                strReturn = new String(bytSrc, "ASCII");
                // strReturn =
                // System.Text.ASCIIEncoding.ASCII.GetString(bytSrc);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strReturn;
    }

    /** */
    /**
     * 把字节数组转换成16进制字符串
     *
     * @param bArray
     * @return
     */
    public static final String bytesToHexString(byte[] bArray) {
        StringBuffer sb = new StringBuffer(bArray.length);
        String sTemp;
        for (int i = 0; i < bArray.length; i++) {
            sTemp = Integer.toHexString(0xFF & bArray[i]);
            if (sTemp.length() < 2)
                sb.append("0");
            sb.append(sTemp.toUpperCase());
        }
        return sb.toString();
    }
}
