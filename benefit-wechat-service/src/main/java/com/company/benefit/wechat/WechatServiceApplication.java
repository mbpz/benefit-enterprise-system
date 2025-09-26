package com.company.benefit.wechat;

import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 微信服务启动类
 */
@SpringBootApplication
@EnableDubbo
public class WechatServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(WechatServiceApplication.class, args);
    }
}
