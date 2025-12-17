package com.brsx.torocus.common.util.sms;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 短信配置
 *
 * @author colonel_zhou
 * @date 2019-10-22
 */
@Component
public class TencentSmsConfig {

    @Value("${tencent.sms.appid}")
    private int appid;

    @Value("${tencent.sms.appkey}")
    private String appkey;


    @Value("${tencent.sms.nationcode}")
    private String nationcode;

    @Value("${tencent.sms.defaultsign}")
    private String defaultSign;

    public int getAppid() {
        return appid;
    }

    public void setAppid(int appid) {
        this.appid = appid;
    }

    public String getAppkey() {
        return appkey;
    }

    public void setAppkey(String appkey) {
        this.appkey = appkey;
    }

    public String getNationcode() {
        return nationcode;
    }

    public void setNationcode(String nationcode) {
        this.nationcode = nationcode;
    }

    public String getDefaultSign() {
        return defaultSign;
    }

    public void setDefaultSign(String defaultSign) {
        this.defaultSign = defaultSign;
    }


}
