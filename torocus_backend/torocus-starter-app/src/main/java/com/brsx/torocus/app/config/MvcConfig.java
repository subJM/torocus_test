package com.brsx.torocus.app.config;

import com.brsx.torocus.app.interceptor.AppLoginInterceptor;
import com.brsx.torocus.app.interceptor.I18nInterceptor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@EnableWebMvc
@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Autowired
    private Environment evn;

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AppLoginInterceptor()).
        addPathPatterns("/**").
        excludePathPatterns("/app/user/login").
        excludePathPatterns("/app/user/loginBySms").
        excludePathPatterns("/app/user/logout").
        excludePathPatterns("/app/userReg/register").
        excludePathPatterns("/app/userReg/forgotpwd").
        excludePathPatterns("/app/sms/sendMsg").
        excludePathPatterns("/app/sms/findMsgCodeInfo").
        excludePathPatterns("/sysConfig/sys/config/run/info").
        excludePathPatterns("/app/sysNotice/read").
        excludePathPatterns("/user/test").
        excludePathPatterns("/crypto/prices"). // 실시간 가격 API
        excludePathPatterns("/crypto/chart/**"). // 차트 데이터 API

        excludePathPatterns("/openapi/bit/notice").
        excludePathPatterns("/openapi/gm/user/auth").
        excludePathPatterns("/openapi/gm/user/auth/refresh").
        excludePathPatterns("/openapi/gm/user/info").
        excludePathPatterns("/openapi/gm/match/result/notice").
        excludePathPatterns("/openapi/gm/use/auth/free").
        excludePathPatterns("/openapi/gm/use/amount/sguo").
        excludePathPatterns("/openapi/gm/use/amount/order").
        excludePathPatterns("/openapi/gm/game/balance/logs").
        excludePathPatterns("/openapi/gm/game/balance/swap").
        excludePathPatterns("/swagger-ui.html","/swagger-resources/**","/webjars/**").
//        excludePathPatterns("/userWallet/amount/swap").
        excludePathPatterns("/error")
        // 静态资源和邀请页不拦截
        .excludePathPatterns("/invite/**", "/static/**");
    	
    	registry.addInterceptor(new I18nInterceptor()).
        addPathPatterns("/**")
        ;
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (evn.getProperty("swagger.enabled", boolean.class, false)) {
            registry.addResourceHandler("/swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
            registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        }
        registry.addResourceHandler("/invite/**").addResourceLocations("classpath:/static/invite/");
        registry.addResourceHandler("/static/**").addResourceLocations("classpath:/static/");
    }

}
