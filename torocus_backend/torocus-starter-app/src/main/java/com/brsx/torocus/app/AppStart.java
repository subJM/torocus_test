package com.brsx.torocus.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication(exclude = {
    DataSourceAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.metrics.SystemMetricsAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.metrics.JvmMetricsAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.metrics.MetricsAutoConfiguration.class
})
@ComponentScan(basePackages = {"com.brsx.torocus"})
@EnableAsync
public class AppStart {

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(AppStart.class, args);
        
        //MessageSource messageSource = run;
        
        //String message = messageSource.getMessage("a", null, Locale.US);
        //System.out.println(message);
        //message = messageSource.getMessage("a", null, Locale.KOREA);
        //System.out.println(message);
        
    }

}
