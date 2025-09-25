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
        
        // 查找用户
        User user = userRepository.findByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 检查用户状态
        if (user.getStatus() != 1) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), "USER");
        
        // 构建响应
        UserLoginResponse response = new UserLoginResponse();
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setAccessToken(token);
        response.setExpiresIn(86400L);
        
        log.info("用户登录成功: userId={}, username={}", user.getId(), user.getUsername());
        return response;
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
}
