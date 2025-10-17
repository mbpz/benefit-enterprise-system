package com.company.benefit.user.application.service.impl;

import com.company.benefit.shared.util.JwtUtil;
import com.company.benefit.user.application.dto.UserLoginRequest;
import com.company.benefit.user.application.dto.UserLoginResponse;
import com.company.benefit.user.application.service.UserApplicationService;
import com.company.benefit.user.domain.entity.User;
import com.company.benefit.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.company.benefit.shared.util.AESCryptoUtil;

import java.time.LocalDateTime;

/**
 * 用户应用服务实现
 */
@Slf4j
@Service
public class UserApplicationServiceImpl implements UserApplicationService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    
    public UserApplicationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
    
    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        log.info("用户登录: username={}", request.getUsername());
        
        try {
            // 查找用户
            log.info("开始查找用户: username={}", request.getUsername());
            User user = userRepository.findByUsername(request.getUsername());
            if (user == null) {
                log.error("用户不存在: username={}", request.getUsername());
                throw new RuntimeException("用户不存在");
            }
            log.info("找到用户: userId={}, username={}, status={}", user.getId(), user.getUsername(), user.getStatus());
            
            // 验证密码 - 使用AES解密比较
            boolean passwordMatch = testPasswordComparison(request.getPassword(), user.getPassword(), request.getUsername());
            if (!passwordMatch) {
                log.error("密码错误: username={}", request.getUsername());
                throw new RuntimeException("密码错误");
            }
            
            // 检查用户状态
            log.info("检查用户状态: status={}", user.getStatus());
            if (user.getStatus() != 1) {
                log.error("用户已被禁用: username={}, status={}", request.getUsername(), user.getStatus());
                throw new RuntimeException("用户已被禁用");
            }
            
            // 生成JWT Token
            log.info("开始生成JWT Token");
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), "USER");
            log.info("JWT Token生成成功");
            
            // 构建响应
            log.info("构建登录响应");
            UserLoginResponse response = new UserLoginResponse();
            response.setUserId(user.getId());
            response.setUsername(user.getUsername());
            response.setNickname(user.getRealName()); // 使用realName作为昵称
            response.setAvatar(""); // 暂时为空
            response.setAccessToken(token);
            response.setExpiresIn(86400L);
            
            log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
            return response;
        } catch (Exception e) {
            log.error("用户登录失败: username={}, error={}", request.getUsername(), e.getMessage(), e);
            throw e;
        }
    }
    
    @Override
    public User getUserById(Long userId) {
        log.info("获取用户信息: userId={}", userId);
        
        User user = userRepository.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        log.info("获取用户信息成功: userId={}, username={}", userId, user.getUsername());
        return user;
    }
    
    @Override
    @Transactional
    public User createUser(User user) {
        log.info("创建用户: username={}", user.getUsername());
        
        // 检查用户名是否已存在
        User existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        
        // 保存用户
        userRepository.insert(user);
        
        log.info("创建用户成功: userId={}, username={}", user.getId(), user.getUsername());
        return user;
    }
    
    @Override
    @Transactional
    public User updateUser(User user) {
        log.info("更新用户: userId={}, username={}", user.getId(), user.getUsername());
        
        // 检查用户是否存在
        User existingUser = userRepository.selectById(user.getId());
        if (existingUser == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 更新用户信息
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.updateById(user);
        
        log.info("更新用户成功: userId={}", user.getId());
        return user;
    }
    
    @Override
    @Transactional
    public void deleteUser(Long userId) {
        log.info("删除用户: userId={}", userId);
        
        // 检查用户是否存在
        User user = userRepository.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 删除用户
        userRepository.deleteById(userId);
        
        log.info("删除用户成功: userId={}", userId);
    }
    
    /**
     * 测试密码对比方法 - 用于日志记录和调试
     * @param requestPassword 前端传来的加密密码
     * @param dbPassword 数据库中存储的加密密码
     * @param username 用户名
     * @return 密码是否匹配
     */
    private boolean testPasswordComparison(String requestPassword, String dbPassword, String username) {
        log.info("=== 密码对比测试开始 ===");
        log.info("用户名: {}", username);
        log.info("请求密码(加密): {}", requestPassword);
        log.info("数据库密码(加密): {}", dbPassword);
        
        boolean passwordMatch = false;
        try {
            // 解密请求中的密码
            String decryptedRequestPassword = AESCryptoUtil.decryptPassword(requestPassword);
            log.info("解密后的请求密码: {}", decryptedRequestPassword);
            
            // 解密数据库中的密码
            String decryptedDbPassword = AESCryptoUtil.decryptPassword(dbPassword);
            log.info("解密后的数据库密码: {}", decryptedDbPassword);
            
            // 比较解密后的密码
            passwordMatch = decryptedRequestPassword.equals(decryptedDbPassword);
            log.info("密码对比结果: {}", passwordMatch);
            
        } catch (Exception e) {
            log.error("密码解密失败: {}", e.getMessage(), e);
            passwordMatch = false;
        }
        
        log.info("=== 密码对比测试结束 ===");
        return passwordMatch;
    }
}
