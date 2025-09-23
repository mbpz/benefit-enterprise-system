package com.company.benefit.modules.user.application.service.impl;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.user.application.dto.LoginRequest;
import com.company.benefit.modules.user.application.dto.LoginResult;
import com.company.benefit.modules.user.application.service.UserApplicationService;
import com.company.benefit.modules.user.domain.entity.AdminUser;
import com.company.benefit.modules.user.domain.entity.UserAddress;
import com.company.benefit.modules.user.domain.repository.AdminUserRepository;
import com.company.benefit.modules.user.domain.repository.UserAddressRepository;
import com.company.benefit.modules.user.domain.service.UserDomainService;
import com.company.benefit.modules.shared.infrastructure.util.JwtUtil;
import com.company.benefit.modules.shared.infrastructure.util.RedisUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户应用服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserApplicationServiceImpl implements UserApplicationService {
    
    private final AdminUserRepository adminUserRepository;
    private final UserAddressRepository userAddressRepository;
    private final UserDomainService userDomainService;
    private final JwtUtil jwtUtil;
    private final RedisUtil redisUtil;
    
    @Override
    @Transactional
    public LoginResult login(LoginRequest request) {
        log.info("用户登录请求: {}", request.getUsername());
        
        // 查找用户
        AdminUser user = adminUserRepository.findByUsername(request.getUsername());
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        // 验证用户状态
        if (!user.isActive()) {
            throw new RuntimeException("用户已被禁用");
        }
        
        // 验证密码
        if (!userDomainService.validateUserLogin(user, request.getPassword())) {
            throw new RuntimeException("密码错误");
        }
        
        // 生成JWT token
        String token = jwtUtil.generateToken(user.getUsername(), user.getId());
        
        // 存储token到Redis
        redisUtil.set("user:token:" + user.getUsername(), token, 3600);
        
        // 更新最后登录时间
        user.setUpdatedAt(java.time.LocalDateTime.now());
        adminUserRepository.updateById(user);
        
        log.info("用户登录成功: {}", request.getUsername());
        
        return new LoginResult(token, user, 3600L);
    }
    
    @Override
    public void logout(String token) {
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            redisUtil.delete("user:token:" + username);
            log.info("用户登出成功: {}", username);
        } catch (Exception e) {
            log.warn("用户登出失败: {}", e.getMessage());
        }
    }
    
    @Override
    public AdminUser validateToken(String token) {
        try {
            String username = jwtUtil.getUsernameFromToken(token);
            
            // 检查Redis中的token
            String redisToken = (String) redisUtil.get("user:token:" + username);
            if (redisToken == null || !redisToken.equals(token)) {
                return null;
            }
            
            // 检查token是否过期
            if (jwtUtil.isTokenExpired(token)) {
                redisUtil.delete("user:token:" + username);
                return null;
            }
            
            // 获取用户信息
            AdminUser user = adminUserRepository.findByUsername(username);
            if (user == null || !user.isActive()) {
                return null;
            }
            
            return user;
        } catch (Exception e) {
            log.warn("Token验证失败: {}", e.getMessage());
            return null;
        }
    }
    
    @Override
    public List<UserAddress> getUserAddresses(Long userId) {
        return userAddressRepository.findByUserId(userId);
    }
    
    @Override
    @Transactional
    public UserAddress addUserAddress(UserAddress address) {
        // 验证地址信息
        if (!userDomainService.validateAddress(address)) {
            throw new RuntimeException("地址信息不完整");
        }
        
        // 如果是默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userDomainService.setDefaultAddress(address);
        }
        
        address.setCreateTime(java.time.LocalDateTime.now());
        address.setUpdateTime(java.time.LocalDateTime.now());
        
        userAddressRepository.insert(address);
        
        log.info("添加用户地址成功: userId={}, addressId={}", address.getUserId(), address.getId());
        
        return address;
    }
    
    @Override
    @Transactional
    public UserAddress updateUserAddress(UserAddress address) {
        UserAddress existingAddress = userAddressRepository.selectById(address.getId());
        if (existingAddress == null) {
            throw new RuntimeException("地址不存在");
        }
        
        // 验证地址信息
        if (!userDomainService.validateAddress(address)) {
            throw new RuntimeException("地址信息不完整");
        }
        
        // 如果是默认地址，先取消其他默认地址
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            userDomainService.setDefaultAddress(address);
        }
        
        address.setUpdateTime(java.time.LocalDateTime.now());
        userAddressRepository.updateById(address);
        
        log.info("更新用户地址成功: addressId={}", address.getId());
        
        return address;
    }
    
    @Override
    @Transactional
    public void deleteUserAddress(Long addressId) {
        UserAddress address = userAddressRepository.selectById(addressId);
        if (address == null) {
            throw new RuntimeException("地址不存在");
        }
        
        userAddressRepository.deleteById(addressId);
        
        log.info("删除用户地址成功: addressId={}", addressId);
    }
    
    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        UserAddress address = userAddressRepository.selectById(addressId);
        if (address == null) {
            throw new RuntimeException("地址不存在");
        }
        
        if (!address.getUserId().equals(userId)) {
            throw new RuntimeException("地址不属于当前用户");
        }
        
        userDomainService.setDefaultAddress(address);
        
        log.info("设置默认地址成功: userId={}, addressId={}", userId, addressId);
    }
}
