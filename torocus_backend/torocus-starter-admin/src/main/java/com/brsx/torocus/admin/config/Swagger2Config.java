package com.brsx.torocus.admin.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.ParameterBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.schema.ModelRef;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Parameter;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;


@Configuration
@EnableSwagger2
@ConditionalOnProperty(name = "swagger.enabled", havingValue = "true", matchIfMissing = false)
public class Swagger2Config {


    @Bean
    public Docket createCommonRestApi() {// 创建common API基本信息

        List<Parameter> globalParamList = new ArrayList<Parameter>();
        ParameterBuilder sessionIdParBud = new ParameterBuilder();
        sessionIdParBud.name("sessionId").description("会话标识").required(false).parameterType("header").modelRef(new ModelRef("string"));
        globalParamList.add(sessionIdParBud.build());

        return new Docket(DocumentationType.SWAGGER_2).groupName("admin")
                .apiInfo(commonApiInfo())
                .enable(true)
                .select()
                .apis(RequestHandlerSelectors.basePackage("com.brsx.torocus.admin.web"))// 扫描该包下的所有需要在Swagger中展示的API，@ApiIgnore注解标注的除外
                .paths(PathSelectors.any()).build().globalOperationParameters(globalParamList);
    }

    private ApiInfo commonApiInfo() {// 创建API的基本信息，这些信息会在Swagger UI中进行显示
        return new ApiInfoBuilder()
                .title("由Swagger2构建的三分天下电商平台后台admin服务的RESTful APIs")// API 标题
                .description("Public Core Platform的RESTful APIs")// API描述
                .contact("coloenl_zhou@qq.com")// 联系人
                .version("1.0")// 版本号
                .build();
    }

}
