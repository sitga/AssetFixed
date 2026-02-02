package com.company.assetfixed.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
  @Bean
  public OpenAPI assetFixedOpenApi() {
    return new OpenAPI().info(
      new Info()
        .title("固定资产管理系统接口文档")
        .description("用于资产台账、审批、组织管理、折旧、附件与审计等模块的接口说明。")
        .version("v1")
        .contact(new Contact().name("系统运维团队"))
        .license(new License().name("企业内网使用"))
    );
  }
}
