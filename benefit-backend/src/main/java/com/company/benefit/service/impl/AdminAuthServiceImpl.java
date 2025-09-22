package com.company.benefit.service.impl;

import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.AdminUser;
import com.company.benefit.model.LoginResult;
import com.company.benefit.repository.AdminUserRepository;
import com.company.benefit.service.AdminAuthService;
import com.company.benefit.utils.JwtUtil;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * 管理员认证服务实现
 */
@Service
@Transactional
@RequiredArgsConstructor
public class AdminAuthServiceImpl implements AdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;

    @Override
    public LoginResult login(String username, String password) {
        // 1. 查询用户
        AdminUser user = adminUserRepository.findByUsername(username);
        if (user == null || user.getStatus() != 1) {
            throw new BusinessException("用户不存在或已禁用");
        }
        
        // 2. 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        
        // 3. 生成JWT Token
        String token = jwtUtil.generateToken(user.getUsername(), "admin");
        
        // 4. 缓存用户信息
        redisUtil.set("admin:token:" + token, user, (int) Duration.ofHours(24).getSeconds());
        
        // 5. 返回登录结果
        LoginResult result = new LoginResult();
        result.setToken(token);
        result.setUser(user);
        return result;
    }

    @Override
    public AdminUser validateToken(String token) {
        try {
            // 1. 验证JWT格式和过期时间
            if (!jwtUtil.validateToken(token)) {
                return null;
            }
            
            // 2. 检查Redis缓存
            String username = jwtUtil.getUsernameFromToken(token);
            AdminUser user = redisUtil.get("admin:token:" + token, AdminUser.class);
            if (user == null) {
                return null;
            }
            
            // 3. 刷新缓存有效期
            redisUtil.expire("admin:token:" + token, (int) Duration.ofHours(24).getSeconds());
            return user;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void logout(String token) {
        // 清除Redis中的token
        redisUtil.del("admin:token:" + token);
    }
}
