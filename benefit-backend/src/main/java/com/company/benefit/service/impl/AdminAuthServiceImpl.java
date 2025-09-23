package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.exception.BusinessException;
import com.company.benefit.model.AdminUser;
import com.company.benefit.model.LoginResult;
import com.company.benefit.repository.AdminUserRepository;
import com.company.benefit.service.AdminAuthService;
import com.company.benefit.utils.JwtUtil;
import com.company.benefit.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * 管理员认证服务实现
 */
@Slf4j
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
        log.info("管理员登录请求开始，用户名: {}", username);
        
        try {
            // 1. 查询用户
            QueryWrapper<AdminUser> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("username", username);
            AdminUser user = adminUserRepository.selectOne(queryWrapper);
            
            if (user == null) {
                log.warn("管理员登录失败，用户不存在: {}", username);
                throw new BusinessException("用户不存在或已禁用");
            }
            
            if (user.getStatus() != 1) {
                log.warn("管理员登录失败，用户已禁用: {}", username);
                throw new BusinessException("用户不存在或已禁用");
            }
            
            log.debug("找到管理员用户: {}, 状态: {}", username, user.getStatus());
            
            // 2. 验证密码
            if (!passwordEncoder.matches(password, user.getPassword())) {
                log.warn("管理员登录失败，密码错误: {}", username);
                throw new BusinessException("密码错误");
            }
            
            log.debug("密码验证通过: {}", username);
            
            // 3. 生成JWT Token
            String token = jwtUtil.generateToken(user.getUsername(), "admin");
            log.debug("JWT Token生成成功: {}", username);
            
            // 4. 缓存用户信息
            redisUtil.set("admin:token:" + token, user, (int) Duration.ofHours(24).getSeconds());
            log.debug("用户信息已缓存到Redis: {}", username);
            
            // 5. 返回登录结果
            LoginResult result = new LoginResult();
            result.setToken(token);
            result.setUser(user);
            
            log.info("管理员登录成功: {}, 角色: {}", username, user.getRole());
            return result;
            
        } catch (BusinessException e) {
            log.error("管理员登录业务异常: {}, 错误: {}", username, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("管理员登录系统异常: {}", username, e);
            throw new BusinessException("登录失败，请稍后重试");
        }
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
