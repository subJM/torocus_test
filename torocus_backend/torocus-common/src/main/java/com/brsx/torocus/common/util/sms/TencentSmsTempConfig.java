package com.brsx.torocus.common.util.sms;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 短信模版配置
 *
 * @author colonel_zhou
 * @date 2019-10-22
 */
@Component
public class TencentSmsTempConfig {

    @Value("${tencent.sms.template.defaultId}")
    private int defaultId;

    @Value("${tencent.sms.template.forgetId}")
    private int forgetId;

    @Value("${tencent.sms.template.paypwdId}")
    private int paypwdId;


    public int getDefaultId() {
        return defaultId;
    }

    public void setDefaultId(int defaultId) {
        this.defaultId = defaultId;
    }

    public int getForgetId() {
        return forgetId;
    }

    public void setForgetId(int forgetId) {
        this.forgetId = forgetId;
    }

    public int getPaypwdId() {
        return paypwdId;
    }

    public void setPaypwdId(int paypwdId) {
        this.paypwdId = paypwdId;
    }
}
