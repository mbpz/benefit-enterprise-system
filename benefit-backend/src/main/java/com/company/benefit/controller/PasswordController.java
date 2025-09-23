package com.company.benefit.controller;

import com.company.benefit.util.ApiResponse;
import com.company.benefit.util.PasswordUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 密码管理控制器
 * 提供密码生成、验证、强度检查等API
 */
@Slf4j
@RestController
@RequestMapping("/api/password")
public class PasswordController {

    /**
     * 加密密码
     */
    @PostMapping("/encode")
    public ApiResponse<Map<String, String>> encodePassword(@RequestBody Map<String, String> request) {
        try {
            String rawPassword = request.get("password");
            if (rawPassword == null || rawPassword.trim().isEmpty()) {
                return ApiResponse.error(400, "密码不能为空");
            }
            
            String encodedPassword = PasswordUtil.encode(rawPassword);
            PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(rawPassword);
            
            Map<String, String> result = new HashMap<>();
            result.put("rawPassword", rawPassword);
            result.put("encodedPassword", encodedPassword);
            result.put("strength", strength.getDescription());
            
            log.info("密码加密请求处理成功");
            return ApiResponse.success(result);
            
        } catch (Exception e) {
            log.error("密码加密请求处理失败", e);
            return ApiResponse.error(500, "密码加密失败: " + e.getMessage());
        }
    }

    /**
     * 验证密码
     */
    @PostMapping("/verify")
    public ApiResponse<Map<String, Object>> verifyPassword(@RequestBody Map<String, String> request) {
        try {
            String rawPassword = request.get("rawPassword");
            String encodedPassword = request.get("encodedPassword");
            
            if (rawPassword == null || encodedPassword == null) {
                return ApiResponse.error(400, "原始密码和加密密码都不能为空");
            }
            
            boolean matches = PasswordUtil.matches(rawPassword, encodedPassword);
            PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(rawPassword);
            
            Map<String, Object> result = new HashMap<>();
            result.put("matches", matches);
            result.put("strength", strength.getDescription());
            result.put("message", matches ? "密码匹配" : "密码不匹配");
            
            log.info("密码验证请求处理成功，结果: {}", matches);
            return ApiResponse.success(result);
            
        } catch (Exception e) {
            log.error("密码验证请求处理失败", e);
            return ApiResponse.error(500, "密码验证失败: " + e.getMessage());
        }
    }

    /**
     * 生成随机密码
     */
    @PostMapping("/generate")
    public ApiResponse<Map<String, String>> generatePassword(@RequestBody(required = false) Map<String, Object> request) {
        try {
            int length = DEFAULT_PASSWORD_LENGTH;
            boolean includeSpecialChars = true;
            
            if (request != null) {
                if (request.containsKey("length")) {
                    length = (Integer) request.get("length");
                }
                if (request.containsKey("includeSpecialChars")) {
                    includeSpecialChars = (Boolean) request.get("includeSpecialChars");
                }
            }
            
            String generatedPassword = PasswordUtil.generatePassword(length, includeSpecialChars);
            String encodedPassword = PasswordUtil.encode(generatedPassword);
            PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(generatedPassword);
            
            Map<String, String> result = new HashMap<>();
            result.put("generatedPassword", generatedPassword);
            result.put("encodedPassword", encodedPassword);
            result.put("strength", strength.getDescription());
            result.put("length", String.valueOf(length));
            result.put("includeSpecialChars", String.valueOf(includeSpecialChars));
            
            log.info("随机密码生成请求处理成功，长度: {}", length);
            return ApiResponse.success(result);
            
        } catch (Exception e) {
            log.error("随机密码生成请求处理失败", e);
            return ApiResponse.error(500, "密码生成失败: " + e.getMessage());
        }
    }

    /**
     * 检查密码强度
     */
    @PostMapping("/strength")
    public ApiResponse<Map<String, String>> checkPasswordStrength(@RequestBody Map<String, String> request) {
        try {
            String password = request.get("password");
            if (password == null || password.trim().isEmpty()) {
                return ApiResponse.error(400, "密码不能为空");
            }
            
            PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(password);
            
            Map<String, String> result = new HashMap<>();
            result.put("password", password);
            result.put("strength", strength.getDescription());
            result.put("score", String.valueOf(strength.ordinal()));
            
            log.info("密码强度检查请求处理成功，强度: {}", strength.getDescription());
            return ApiResponse.success(result);
            
        } catch (Exception e) {
            log.error("密码强度检查请求处理失败", e);
            return ApiResponse.error(500, "密码强度检查失败: " + e.getMessage());
        }
    }

    /**
     * 批量生成密码哈希（用于数据库初始化）
     */
    @PostMapping("/batch-encode")
    public ApiResponse<Map<String, Map<String, String>>> batchEncodePasswords(@RequestBody Map<String, String[]> request) {
        try {
            String[] passwords = request.get("passwords");
            if (passwords == null || passwords.length == 0) {
                return ApiResponse.error(400, "密码数组不能为空");
            }
            
            Map<String, Map<String, String>> result = new HashMap<>();
            
            for (String password : passwords) {
                String encodedPassword = PasswordUtil.encode(password);
                PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(password);
                
                Map<String, String> passwordInfo = new HashMap<>();
                passwordInfo.put("rawPassword", password);
                passwordInfo.put("encodedPassword", encodedPassword);
                passwordInfo.put("strength", strength.getDescription());
                
                result.put(password, passwordInfo);
            }
            
            log.info("批量密码加密请求处理成功，数量: {}", passwords.length);
            return ApiResponse.success(result);
            
        } catch (Exception e) {
            log.error("批量密码加密请求处理失败", e);
            return ApiResponse.error(500, "批量密码加密失败: " + e.getMessage());
        }
    }

    private static final int DEFAULT_PASSWORD_LENGTH = 12;
}
