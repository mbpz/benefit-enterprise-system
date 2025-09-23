package com.company.benefit.modules.user.domain.service.impl;

import com.company.benefit.modules.user.domain.entity.AdminUser;
import com.company.benefit.modules.user.domain.entity.UserAddress;
import com.company.benefit.modules.user.domain.repository.UserAddressRepository;
import com.company.benefit.modules.user.domain.service.UserDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户领域服务实现
 */
@Service
@RequiredArgsConstructor
public class UserDomainServiceImpl implements UserDomainService {
    
    private final UserAddressRepository userAddressRepository;
    
    @Override
    public boolean validateUserLogin(AdminUser user, String password) {
        if (user == null || password == null) {
            return false;
        }
        
        // 这里可以添加更复杂的密码验证逻辑
        // 比如密码加密、密码策略检查等
        return user.validatePassword(password);
    }
    
    @Override
    @Transactional
    public void setDefaultAddress(UserAddress address) {
        if (address == null || address.getUserId() == null) {
            throw new IllegalArgumentException("地址信息不完整");
        }
        
        // 取消用户的所有默认地址
        userAddressRepository.clearDefaultByUserId(address.getUserId());
        
        // 设置当前地址为默认地址
        address.setAsDefault();
    }
    
    @Override
    public boolean validateAddress(UserAddress address) {
        if (address == null) {
            return false;
        }
        
        // 验证必填字段
        if (address.getUserId() == null || 
            address.getName() == null || address.getName().trim().isEmpty() ||
            address.getPhone() == null || address.getPhone().trim().isEmpty() ||
            address.getProvince() == null || address.getProvince().trim().isEmpty() ||
            address.getCity() == null || address.getCity().trim().isEmpty() ||
            address.getDistrict() == null || address.getDistrict().trim().isEmpty() ||
            address.getAddress() == null || address.getAddress().trim().isEmpty()) {
            return false;
        }
        
        // 验证手机号格式
        if (!isValidPhone(address.getPhone())) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 验证手机号格式
     */
    private boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        // 简单的手机号格式验证
        return phone.matches("^1[3-9]\\d{9}$");
    }
}
