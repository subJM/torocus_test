package com.brsx.torocus.common.util.sms;

import com.github.qcloudsms.SmsMultiSender;
import com.github.qcloudsms.SmsSingleSender;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class TencentSmsSender implements InitializingBean {

    @Autowired
    private TencentSmsConfig config;

    /**
     * 单发对象
     **/
    public SmsSingleSender singSender;

    /**
     * 群发对象
     **/
    public SmsMultiSender mulSender;

    public void afterPropertiesSet() throws Exception {
        singSender = new SmsSingleSender(config.getAppid(), config.getAppkey());
        mulSender = new SmsMultiSender(config.getAppid(), config.getAppkey());
    }

}
