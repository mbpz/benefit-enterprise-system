package com.company.benefit.shared.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * AES加密解密工具类
 * 与前端CryptoJS.AES保持一致的加密算法
 * 统一前后端加解密逻辑
 */
public class AESCryptoUtil {
    
    // 加密密钥 - 与前端保持一致 (32字节，AES-256)
    private static final String SECRET_KEY = "benefit-system-secret-key-2023-32";
    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/CBC/PKCS5Padding";
    
    /**
     * 使用AES解密密码
     * @param encryptedPassword 加密的密码
     * @return 解密后的密码
     */
    public static String decryptPassword(String encryptedPassword) {
        try {
            // 截取前32字节作为密钥
            byte[] keyBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
            byte[] key32 = new byte[32];
            System.arraycopy(keyBytes, 0, key32, 0, Math.min(keyBytes.length, 32));
            
            SecretKeySpec secretKey = new SecretKeySpec(key32, ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(getKey32().substring(0, 16).getBytes(StandardCharsets.UTF_8));
            
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);
            
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedPassword);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);
            
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("密码解密失败", e);
        }
    }
    
    /**
     * 使用AES加密密码
     * @param password 原始密码
     * @return 加密后的密码
     */
    public static String encryptPassword(String password) {
        try {
            // 截取前32字节作为密钥
            byte[] keyBytes = SECRET_KEY.getBytes(StandardCharsets.UTF_8);
            byte[] key32 = new byte[32];
            System.arraycopy(keyBytes, 0, key32, 0, Math.min(keyBytes.length, 32));
            
            SecretKeySpec secretKey = new SecretKeySpec(key32, ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(getKey32().substring(0, 16).getBytes(StandardCharsets.UTF_8));
            
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);
            
            byte[] encryptedBytes = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("密码加密失败", e);
        }
    }
    
    /**
     * 验证加密密码格式
     * @param encryptedPassword 加密的密码
     * @return 是否为有效的加密密码格式
     */
    public static boolean isValidEncryptedPassword(String encryptedPassword) {
        try {
            Base64.getDecoder().decode(encryptedPassword);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 测试加密解密功能
     * @param password 测试密码
     */
    public static void testEncryption(String password) {
        System.out.println("=== AES加密解密测试 ===");
        System.out.println("原始密码: " + password);
        
        String encrypted = encryptPassword(password);
        System.out.println("加密结果: " + encrypted);
        
        String decrypted = decryptPassword(encrypted);
        System.out.println("解密结果: " + decrypted);
        
        boolean matches = password.equals(decrypted);
        System.out.println("验证结果: " + (matches ? "✓ 成功" : "✗ 失败"));
        System.out.println("========================");
    }
    
    /**
     * 获取32字节密钥字符串
     * @return 32字节密钥
     */
    private static String getKey32() {
        return SECRET_KEY.substring(0, 32);
    }
    
    /**
     * 主方法 - 用于测试
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            testEncryption(args[0]);
        } else {
            testEncryption("admin123");
        }
    }
}
