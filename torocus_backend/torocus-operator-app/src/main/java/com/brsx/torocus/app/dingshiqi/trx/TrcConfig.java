package com.brsx.torocus.app.dingshiqi.trx;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.tron.trident.core.ApiWrapper;

/**
 * @Date 2023/1/28
 * @Description
 **/
//@Configuration
//@Slf4j
//@Getter
public class TrcConfig {

    @Bean("apiWrapper1")
    public ApiWrapper apiWrapper() {
        return ApiWrapper.ofMainnet("ecb993a4a9be09eaf03d6d6d4fcb4b5e5b2bafeadc5496cf3a3be45f8d2d505c", "4b251ab3-0270-44fd-b4cb-b4e422a28c32");
    }

    @Bean("apiWrapper2")
    public ApiWrapper apiWrapper2() {
        return ApiWrapper.ofMainnet("16b4afab4d3ac9272b787cd4541ba1c986505f86b9b8f7d0f511db14cdb3a637", "ff7cecae-b5b2-47f5-bca1-e088c0159653");
    }

    @Bean("apiWrapper3")
    public ApiWrapper apiWrapper3() {
        return ApiWrapper.ofMainnet("46f692cc90d3f24aed2a59018e9dc1dc2c555b9f17e83a6177c8debb9c882c3a", "2a0ba856-d4c3-4d59-bd58-50755a4d46a7");
    }

    @Bean("apiWrapper4")
    public ApiWrapper apiWrapper4() {
        return ApiWrapper.ofMainnet("61887eff23d0ac5706cf7458aea6595668d217d973a90fcd78d5599f415e2133", "8f902ae0-a2a2-409c-a408-9074cdd45ea8");
    }

    @Bean("apiWrapper5")
    public ApiWrapper apiWrapper5() {
        return ApiWrapper.ofMainnet("9d9b080092ae400d8dc1b32fecac86a6f886b0a5c0e72f8818604525bdfc1dc2", "d1d04237-ef1f-4b33-882f-e40bd864e29b");
    }

    @Bean("apiWrapper6")
    public ApiWrapper apiWrapper6() {
        return ApiWrapper.ofMainnet("8a71e320aaf49507fff109df6680ab8c0ba5923aa382d4c0eef7812ba2c06f78", "71b36baa-588e-4806-9c65-6060b45dae80");
    }

    @Bean("apiShastaWrapper")
    public ApiWrapper apiWrapperShasta() {
        return ApiWrapper.ofShasta("0f718355d74e028b1ce9f7ce848ead6a6ebacf8a211d23bf0d6674eb9cba7d7c");
    }
}
