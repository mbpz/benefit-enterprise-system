package com.company.benefit.modules.user.infrastructure.controller;

import com.company.benefit.modules.shared.application.dto.ApiResponse;
import com.company.benefit.modules.user.application.dto.LoginRequest;
import com.company.benefit.modules.user.application.dto.LoginResult;
import com.company.benefit.modules.user.application.service.UserApplicationService;
import com.company.benefit.modules.user.domain.entity.AdminUser;
import com.company.benefit.modules.user.domain.entity.UserAddress;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserApplicationService userApplicationService;
    
    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@Valid @RequestBody LoginRequest request) {
        log.info("收到用户登录请求: {}", request.getUsername());
        
        try {
            LoginResult result = userApplicationService.login(request);
            log.info("用户登录请求处理成功: {}", request.getUsername());
            return ApiResponse.success(result);
        } catch (Exception e) {
            log.error("用户登录请求处理失败: {}, 错误: {}", request.getUsername(), e.getMessage());
            return ApiResponse.error(500, e.getMessage());
        }
    }
    
    /**
     * 管理员登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String token) {
        String authToken = token.replace("Bearer ", "");
        userApplicationService.logout(authToken);
        return ApiResponse.success();
    }
    
    /**
     * 获取管理员信息
     */
    @PostMapping("/info")
    public ApiResponse<AdminUser> getInfo(@RequestBody AdminInfoRequest request) {
        String authToken = request.getToken().replace("Bearer ", "");
        AdminUser user = userApplicationService.validateToken(authToken);
        if (user == null) {
            return ApiResponse.error("登录已过期");
        }
        return ApiResponse.success(user);
    }
    
    /**
     * 获取用户地址列表
     */
    @PostMapping("/addresses")
    public ApiResponse<List<UserAddress>> getUserAddresses(@RequestBody UserAddressListRequest request) {
        List<UserAddress> addresses = userApplicationService.getUserAddresses(request.getUserId());
        return ApiResponse.success(addresses);
    }
    
    /**
     * 添加用户地址
     */
    @PostMapping("/addresses/add")
    public ApiResponse<UserAddress> addUserAddress(@RequestBody UserAddress address) {
        UserAddress result = userApplicationService.addUserAddress(address);
        return ApiResponse.success(result);
    }
    
    /**
     * 更新用户地址
     */
    @PostMapping("/addresses/update")
    public ApiResponse<UserAddress> updateUserAddress(@RequestBody UserAddressUpdateRequest request) {
        UserAddress address = request.getAddress();
        address.setId(request.getId());
        UserAddress result = userApplicationService.updateUserAddress(address);
        return ApiResponse.success(result);
    }
    
    /**
     * 删除用户地址
     */
    @PostMapping("/addresses/delete")
    public ApiResponse<Void> deleteUserAddress(@RequestBody UserAddressDeleteRequest request) {
        userApplicationService.deleteUserAddress(request.getId());
        return ApiResponse.success();
    }
    
    /**
     * 设置默认地址
     */
    @PostMapping("/addresses/default")
    public ApiResponse<Void> setDefaultAddress(@RequestBody UserAddressDefaultRequest request) {
        userApplicationService.setDefaultAddress(request.getUserId(), request.getId());
        return ApiResponse.success();
    }
    
    // 请求对象类
    public static class AdminInfoRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }
    
    public static class UserAddressListRequest {
        private Long userId;
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
    }
    
    public static class UserAddressUpdateRequest {
        private Long id;
        private UserAddress address;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public UserAddress getAddress() { return address; }
        public void setAddress(UserAddress address) { this.address = address; }
    }
    
    public static class UserAddressDeleteRequest {
        private Long id;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
    
    public static class UserAddressDefaultRequest {
        private Long userId;
        private Long id;
        
        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }
}
