package com.brsx.torocus.admin.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.brsx.torocus.admin.interceptor.I18nInterceptor;
import com.brsx.torocus.admin.interceptor.PcLoginInterceptor;


@EnableWebMvc
@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Autowired
    private Environment evn;

    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new PcLoginInterceptor()).
                addPathPatterns("/**").
                excludePathPatterns("/admin/login").
                excludePathPatterns("/admin/logout").
                excludePathPatterns("/admin/user/export").
                excludePathPatterns("/admin/userWalletBittsLog/export").
                excludePathPatterns("/sUserLogin/inby/**").
                excludePathPatterns("/admin/test/compute").
                excludePathPatterns("/admin/rebate/withdrawal/**").
                excludePathPatterns("/swagger-ui.html","/swagger-resources/**","/webjars/**").
                excludePathPatterns("/cback/**").

                excludePathPatterns("/error");
        
        registry.addInterceptor(new I18nInterceptor()).
        addPathPatterns("/**")
        ;
    }

    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (evn.getProperty("swagger.enabled", boolean.class, false)) {
            registry.addResourceHandler("/swagger-ui.html").addResourceLocations("classpath:/META-INF/resources/");
            registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
        }

    }

}
