package com.brsx.torocus.common.util.wechat;

import java.io.InputStream;

/**
 * 微信支付配置类
 *
 * @author colonel_zhou
 * 2019 年 上午9:27:51
 */
public class WstoreWXPayConfig extends WXPayConfig implements IWXPayDomain {

    //appid
    private String appid;
    //商户号
    private String mchId;
    //密匙
    private String secretKey;
    //域名
    private String domain;
    //cert
    private String certPath;

    public WstoreWXPayConfig(String appid, String mchId, String secretKey, String domain, String certPath) {
        super();
        this.appid = appid;
        this.mchId = mchId;
        this.secretKey = secretKey;
        this.domain = domain;
        this.certPath = certPath;
    }

    @Override
    String getAppID() {
        return this.appid;
    }

    @Override
    String getMchID() {
        return this.mchId;
    }

    @Override
    public String getKey() {
        return this.secretKey;
    }

    @Override
    InputStream getCertStream() {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    IWXPayDomain getWXPayDomain() {
        return this;
    }

    @Override
    public void report(String domain, long elapsedTimeMillis, Exception ex) {
        // TODO Auto-generated method stub

    }

    @Override
    public DomainInfo getDomain(WXPayConfig config) {
        return new DomainInfo(this.domain, false);
    }

}
