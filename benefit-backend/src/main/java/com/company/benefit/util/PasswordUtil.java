package com.company.benefit.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Random;

/**
 * 密码工具类
 * 提供密码加密、验证、生成等功能
 */
@Slf4j
@Component
public class PasswordUtil {

    private static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final Random random = new SecureRandom();
    
    // 密码字符集
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String NUMBERS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()_+-=[]{}|;:,.<>?";
    
    // 默认密码长度
    private static final int DEFAULT_PASSWORD_LENGTH = 12;

    /**
     * 加密密码
     * @param rawPassword 明文密码
     * @return 加密后的密码
     */
    public static String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        
        String encodedPassword = passwordEncoder.encode(rawPassword);
        log.debug("密码加密完成，长度: {}", encodedPassword.length());
        return encodedPassword;
    }

    /**
     * 验证密码
     * @param rawPassword 明文密码
     * @param encodedPassword 加密后的密码
     * @return 是否匹配
     */
    public static boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);
        log.debug("密码验证结果: {}", matches);
        return matches;
    }

    /**
     * 生成随机密码
     * @param length 密码长度
     * @param includeSpecialChars 是否包含特殊字符
     * @return 生成的密码
     */
    public static String generatePassword(int length, boolean includeSpecialChars) {
        if (length < 4) {
            throw new IllegalArgumentException("密码长度不能少于4位");
        }
        
        StringBuilder password = new StringBuilder();
        String charset = LOWERCASE + UPPERCASE + NUMBERS;
        
        if (includeSpecialChars) {
            charset += SPECIAL_CHARS;
        }
        
        // 确保密码包含至少一个小写字母、一个大写字母和一个数字
        password.append(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        password.append(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        password.append(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
        
        if (includeSpecialChars) {
            password.append(SPECIAL_CHARS.charAt(random.nextInt(SPECIAL_CHARS.length())));
        }
        
        // 填充剩余长度
        for (int i = password.length(); i < length; i++) {
            password.append(charset.charAt(random.nextInt(charset.length())));
        }
        
        // 打乱字符顺序
        String result = shuffleString(password.toString());
        log.info("生成随机密码，长度: {}, 包含特殊字符: {}", length, includeSpecialChars);
        return result;
    }

    /**
     * 生成默认长度的随机密码
     * @return 生成的密码
     */
    public static String generatePassword() {
        return generatePassword(DEFAULT_PASSWORD_LENGTH, true);
    }

    /**
     * 生成简单密码（仅字母和数字）
     * @param length 密码长度
     * @return 生成的密码
     */
    public static String generateSimplePassword(int length) {
        return generatePassword(length, false);
    }

    /**
     * 验证密码强度
     * @param password 密码
     * @return 密码强度等级
     */
    public static PasswordStrength checkPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return PasswordStrength.WEAK;
        }
        
        int score = 0;
        
        // 长度检查
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        
        // 字符类型检查
        if (password.matches(".*[a-z].*")) score++; // 小写字母
        if (password.matches(".*[A-Z].*")) score++; // 大写字母
        if (password.matches(".*[0-9].*")) score++; // 数字
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?].*")) score++; // 特殊字符
        
        // 复杂度检查
        if (password.length() >= 8 && 
            password.matches(".*[a-z].*") && 
            password.matches(".*[A-Z].*") && 
            password.matches(".*[0-9].*")) {
            score++;
        }
        
        if (score <= 2) return PasswordStrength.WEAK;
        if (score <= 4) return PasswordStrength.MEDIUM;
        if (score <= 6) return PasswordStrength.STRONG;
        return PasswordStrength.VERY_STRONG;
    }

    /**
     * 生成密码哈希并打印（用于测试）
     * @param password 明文密码
     */
    public static void printPasswordHash(String password) {
        String hash = encode(password);
        System.out.println("=====================================");
        System.out.println("明文密码: " + password);
        System.out.println("BCrypt哈希: " + hash);
        System.out.println("验证结果: " + matches(password, hash));
        System.out.println("密码强度: " + checkPasswordStrength(password));
        System.out.println("=====================================");
    }

    /**
     * 批量生成密码哈希（用于数据库初始化）
     * @param passwords 密码数组
     */
    public static void printPasswordHashes(String... passwords) {
        System.out.println("批量生成密码哈希:");
        for (String password : passwords) {
            printPasswordHash(password);
        }
    }

    /**
     * 打乱字符串
     * @param input 输入字符串
     * @return 打乱后的字符串
     */
    private static String shuffleString(String input) {
        char[] characters = input.toCharArray();
        for (int i = 0; i < characters.length; i++) {
            int randomIndex = random.nextInt(characters.length);
            char temp = characters[i];
            characters[i] = characters[randomIndex];
            characters[randomIndex] = temp;
        }
        return new String(characters);
    }

    /**
     * 密码强度枚举
     */
    public enum PasswordStrength {
        WEAK("弱"),
        MEDIUM("中等"),
        STRONG("强"),
        VERY_STRONG("非常强");

        private final String description;

        PasswordStrength(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
