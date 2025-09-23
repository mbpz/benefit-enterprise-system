package com.company.benefit.util;

/**
 * 密码生成器命令行工具
 * 用于快速生成密码哈希
 */
public class PasswordGenerator {
    
    public static void main(String[] args) {
        System.out.println("=== 密码生成器工具 ===");
        generateAdminPassword();
        
        if (args.length == 0) {
            printUsage();
            return;
        }
        
        String command = args[0];
        
        switch (command) {
            case "encode":
                if (args.length < 2) {
                    System.out.println("错误: 请提供要加密的密码");
                    return;
                }
                encodePassword(args[1]);
                break;
                
            case "generate":
                generateRandomPassword(args);
                break;
                
            case "admin":
                generateAdminPassword();
                break;
                
            case "test":
                testCommonPasswords();
                break;
                
            default:
                System.out.println("未知命令: " + command);
                generateAdminPassword();
                printUsage();
        }
    }
    
    private static void printUsage() {
        System.out.println("用法:");
        System.out.println("  java PasswordGenerator encode <password>     - 加密指定密码");
        System.out.println("  java PasswordGenerator generate [length]     - 生成随机密码");
        System.out.println("  java PasswordGenerator admin                 - 生成管理员密码");
        System.out.println("  java PasswordGenerator test                  - 测试常见密码");
        System.out.println();
        System.out.println("示例:");
        System.out.println("  java PasswordGenerator encode admin123");
        System.out.println("  java PasswordGenerator generate 12");
        System.out.println("  java PasswordGenerator admin");
    }
    
    private static void encodePassword(String password) {
        System.out.println("加密密码: " + password);
        PasswordUtil.printPasswordHash(password);
    }
    
    private static void generateRandomPassword(String[] args) {
        int length = 12;
        if (args.length > 1) {
            try {
                length = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("错误: 无效的长度参数");
                return;
            }
        }
        
        System.out.println("生成随机密码 (长度: " + length + "):");
        String password = PasswordUtil.generatePassword(length, true);
        PasswordUtil.printPasswordHash(password);
    }
    
    private static void generateAdminPassword() {
        System.out.println("生成管理员密码:");
        String adminPassword = "admin123";
        PasswordUtil.printPasswordHash(adminPassword);
        
        System.out.println("\nSQL更新语句:");
        String hash = PasswordUtil.encode(adminPassword);
        System.out.println("UPDATE admin_user SET password = '" + hash + "' WHERE username = 'admin';");
    }
    
    private static void testCommonPasswords() {
        System.out.println("测试常见密码:");
        String[] commonPasswords = {
            "admin123", "123456", "password", "admin", "root", 
            "test", "demo", "benefit", "system", "welcome"
        };
        
        for (String password : commonPasswords) {
            String hash = PasswordUtil.encode(password);
            boolean matches = PasswordUtil.matches(password, hash);
            PasswordUtil.PasswordStrength strength = PasswordUtil.checkPasswordStrength(password);
            
            System.out.println("密码: " + password + 
                             " | 强度: " + strength.getDescription() + 
                             " | 验证: " + (matches ? "✓" : "✗"));
        }
    }
}
