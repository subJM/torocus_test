package com.brsx.torocus.admin;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;


@SpringBootApplication(exclude = {
    DataSourceAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.metrics.SystemMetricsAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.metrics.JvmMetricsAutoConfiguration.class,
    org.springframework.boot.actuate.autoconfigure.metrics.MetricsAutoConfiguration.class
})
@ComponentScan(basePackages = {"com.brsx.torocus"})
//@EnableAsync
public class AdminStart {

    public static void main(String[] args) {
        ConfigurableApplicationContext run = SpringApplication.run(AdminStart.class, args);
        /**
        //手动处理头像,读取到数据库中
        UserGameRdheadMapper gameRdheadMapper = run.getBean(UserGameRdheadMapper.class);
        
        File root = new File("D:\\www\\headrandom");
        
        if (root.isDirectory()) {
			
        	File[] listFiles = root.listFiles();
        	for (File file : listFiles) {
        		String fileName = file.getName();
        		
				
				UserGameRdhead rdhead = new UserGameRdhead();
				rdhead.setPath("/headrandom/" + fileName);
				gameRdheadMapper.create(rdhead);
			}
		}*/
    }

}
