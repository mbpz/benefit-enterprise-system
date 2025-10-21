package com.company.benefit.product.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 安全配置 - 允许静态资源访问
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Primary
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeRequests()
                // 允许访问静态资源 - 上传文件
                .antMatchers("/upload/**").permitAll()
                // 允许访问健康检查
                .antMatchers("/actuator/health").permitAll()
                // 允许访问API接口
                .antMatchers("/api/**").permitAll()
                // 其他请求需要认证
                .anyRequest().authenticated()
            .and()
            .csrf().disable()
            .httpBasic().disable()
            .formLogin().disable();
        
        return http.build();
    }
}
