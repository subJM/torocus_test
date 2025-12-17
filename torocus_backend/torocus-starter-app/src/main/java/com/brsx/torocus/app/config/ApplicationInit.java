package com.brsx.torocus.app.config;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.brsx.torocus.common.util.AppUtil;

/**
 * 描述: 系统初始化资源
 *
 * @author colonel_zhou
 * 2019 年 下午4:48:51
 * @name:ApplicationInit
 */
@Component
public class ApplicationInit implements ApplicationContextAware, InitializingBean {

    private final static Logger logger = LoggerFactory.getLogger(ApplicationInit.class);

    

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        AppUtil.setApplicationContext(applicationContext);
    }

    /**
     * 在容器加载后,bean工程完成属性配置进行初始化系统资源
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        
    }


    /**
     * 初始化RestTemplate
     * @return
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate(new HttpComponentsClientHttpRequestFactory());
    }
}
