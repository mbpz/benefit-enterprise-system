package com.company.benefit.controller;

import com.company.benefit.model.UserAddress;
import com.company.benefit.service.UserAddressService;
import com.company.benefit.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户地址控制器
 */
@RestController
@RequestMapping("/api/address")
@RequiredArgsConstructor
public class AddressController {

    private final UserAddressService addressService;

    /**
     * 获取地址列表（改为POST）
     */
    @PostMapping("/list")
    public ApiResponse<List<UserAddress>> getAddressList(@RequestBody AddressListRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        return ApiResponse.success(addressService.getAddressList(openid));
    }

    /**
     * 获取默认地址（改为POST）
     */
    @PostMapping("/default")
    public ApiResponse<UserAddress> getDefaultAddress(@RequestBody AddressDefaultRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        return ApiResponse.success(addressService.getDefaultAddress(openid));
    }

    /**
     * 添加地址
     */
    @PostMapping("/add")
    public ApiResponse<UserAddress> addAddress(@RequestBody AddressAddRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        return ApiResponse.success(addressService.addAddress(openid, request.getAddress()));
    }

    /**
     * 更新地址（改为POST）
     */
    @PostMapping("/update")
    public ApiResponse<UserAddress> updateAddress(@RequestBody AddressUpdateRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        return ApiResponse.success(addressService.updateAddress(openid, request.getId(), request.getAddress()));
    }

    /**
     * 删除地址（改为POST）
     */
    @PostMapping("/delete")
    public ApiResponse<Void> deleteAddress(@RequestBody AddressDeleteRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        addressService.deleteAddress(openid, request.getId());
        return ApiResponse.success();
    }

    /**
     * 设置默认地址（改为POST）
     */
    @PostMapping("/set-default")
    public ApiResponse<Void> setDefaultAddress(@RequestBody AddressSetDefaultRequest request) {
        String openid = extractOpenidFromToken(request.getToken());
        addressService.setDefaultAddress(openid, request.getId());
        return ApiResponse.success();
    }

    // 请求对象类
    public static class AddressListRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    public static class AddressDefaultRequest {
        private String token;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    public static class AddressAddRequest {
        private String token;
        private UserAddress address;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public UserAddress getAddress() { return address; }
        public void setAddress(UserAddress address) { this.address = address; }
    }

    public static class AddressUpdateRequest {
        private String token;
        private Long id;
        private UserAddress address;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public UserAddress getAddress() { return address; }
        public void setAddress(UserAddress address) { this.address = address; }
    }

    public static class AddressDeleteRequest {
        private String token;
        private Long id;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }

    public static class AddressSetDefaultRequest {
        private String token;
        private Long id;
        
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
    }

    /**
     * 从token中提取openid
     */
    private String extractOpenidFromToken(String token) {
        // 实际实现需要解析JWT token获取openid
        return "test_openid";
    }
}