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
     * 获取地址列表
     */
    @GetMapping
    public ApiResponse<List<UserAddress>> getAddressList(@RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        return ApiResponse.success(addressService.getAddressList(openid));
    }

    /**
     * 获取默认地址
     */
    @GetMapping("/default")
    public ApiResponse<UserAddress> getDefaultAddress(@RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        return ApiResponse.success(addressService.getDefaultAddress(openid));
    }

    /**
     * 添加地址
     */
    @PostMapping
    public ApiResponse<UserAddress> addAddress(
            @RequestBody UserAddress address,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        return ApiResponse.success(addressService.addAddress(openid, address));
    }

    /**
     * 更新地址
     */
    @PutMapping("/{id}")
    public ApiResponse<UserAddress> updateAddress(
            @PathVariable Long id,
            @RequestBody UserAddress address,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        return ApiResponse.success(addressService.updateAddress(openid, id, address));
    }

    /**
     * 删除地址
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteAddress(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        addressService.deleteAddress(openid, id);
        return ApiResponse.success();
    }

    /**
     * 设置默认地址
     */
    @PatchMapping("/{id}/default")
    public ApiResponse<Void> setDefaultAddress(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        String openid = extractOpenidFromToken(token);
        addressService.setDefaultAddress(openid, id);
        return ApiResponse.success();
    }

    /**
     * 从token中提取openid
     */
    private String extractOpenidFromToken(String token) {
        // 实际实现需要解析JWT token获取openid
        return "test_openid";
    }
}