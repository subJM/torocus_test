package com.brsx.torocus.common.util.aliyun.sms;

import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;

import java.util.Random;

public class SendMsgUtil {

    /**
     * 成功
     */
    public static final int SMS_SEND_OK = 0;
    /**
     * 格式错误
     */
    public static final int SMS_SEND_FORMAT_ERROR = 235710;
    /**
     * 区号错误
     */
    public static final int SMS_MOBILE_AREACODE_NULL = 235702;

    public static String sendSms(AliyunMsg aliyunMsg) throws Exception {

        DefaultProfile profile = DefaultProfile.getProfile(aliyunMsg.getRegionId(), aliyunMsg.getAccessKeyId(), aliyunMsg.getAccessKeySecret());
        IAcsClient client = new DefaultAcsClient(profile);

        CommonRequest request = new CommonRequest();
        request.setSysMethod(MethodType.POST);
        request.setSysDomain(aliyunMsg.getDomain());
        request.setSysVersion("2017-05-25");
        request.setSysAction("SendSms");
        request.setSysRegionId(aliyunMsg.getRegionId());
        request.putQueryParameter("PhoneNumbers", aliyunMsg.getPhone());
        request.putQueryParameter("SignName", aliyunMsg.getSignName());
        request.putQueryParameter("TemplateCode", aliyunMsg.getTemplateCode());
        //验证码
        String code = aliyunMsg.getCode();
        request.putQueryParameter("TemplateParam", "{\"code\":" + code + "}");

        CommonResponse response = client.getCommonResponse(request);
        return response.getData();
    }

    public static String getSixNum() {
        Random random = new Random();
        StringBuffer sb = new StringBuffer();

        for (int i = 0; i < 6; i++) {
            int num = random.nextInt(10);
            if (i == 0 && num == 0) {
                do {
                    num = random.nextInt(10);
                } while (num == 0);
            }
            sb.append(num);
        }

        return sb.toString();
    }
}
