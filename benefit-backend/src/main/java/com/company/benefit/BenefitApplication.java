package com.company.benefit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 管理端服务启动类
 * 专门为管理端提供后台管理功能
 */
@SpringBootApplication
public class BenefitApplication {
    public static void main(String[] args) {
        SpringApplication.run(BenefitApplication.class, args);
    }
}
