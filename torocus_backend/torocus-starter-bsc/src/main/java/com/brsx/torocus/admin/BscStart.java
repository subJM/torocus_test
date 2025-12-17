package com.brsx.torocus.admin;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@ComponentScan(basePackages = {"com.brsx"})
@EnableScheduling
@EnableAsync
public class BscStart {

    public static void main(String[] args) {
        SpringApplication.run(BscStart.class, args);
		System.out.println("(♥◠‿◠)ﾉﾞ  区块链 定时出入金 系统启动成功   ლ(´ڡ`ლ)ﾞ ");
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
