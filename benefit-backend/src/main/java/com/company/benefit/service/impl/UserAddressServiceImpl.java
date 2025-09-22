package com.company.benefit.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.company.benefit.model.UserAddress;
import com.company.benefit.repository.UserAddressRepository;
import com.company.benefit.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserAddressServiceImpl implements UserAddressService {
    
    private final UserAddressRepository userAddressRepository;
    
    @Autowired
    public UserAddressServiceImpl(UserAddressRepository userAddressRepository) {
        this.userAddressRepository = userAddressRepository;
    }
    
    @Override
    public List<UserAddress> getUserAddresses(String userId) {
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("is_default");
        queryWrapper.orderByDesc("created_at");
        return userAddressRepository.selectList(queryWrapper);
    }
    
    @Override
    public List<UserAddress> getAddressList(String userId) {
        return getUserAddresses(userId);
    }
    
    @Override
    public UserAddress createAddress(UserAddress address) {
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        userAddressRepository.insert(address);
        return address;
    }
    
    @Override
    public UserAddress addAddress(String userId, UserAddress address) {
        address.setUserId(userId);
        return createAddress(address);
    }
    
    @Override
    public UserAddress updateAddress(UserAddress address) {
        address.setUpdateTime(LocalDateTime.now());
        userAddressRepository.updateById(address);
        return address;
    }
    
    @Override
    public UserAddress updateAddress(String userId, Long addressId, UserAddress address) {
        address.setId(addressId);
        address.setUserId(userId);
        return updateAddress(address);
    }
    
    @Override
    public void deleteAddress(Long addressId) {
        userAddressRepository.deleteById(addressId);
    }
    
    @Override
    public void deleteAddress(String userId, Long addressId) {
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("id", addressId);
        userAddressRepository.delete(queryWrapper);
    }
    
    @Override
    public UserAddress getDefaultAddress(String userId) {
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("is_default", 1);
        return userAddressRepository.selectOne(queryWrapper);
    }
    
    @Override
    @Transactional
    public void setDefaultAddress(String userId, Long addressId) {
        // 先取消其他默认地址
        QueryWrapper<UserAddress> updateWrapper = new QueryWrapper<>();
        updateWrapper.eq("user_id", userId);
        UserAddress unsetDefault = new UserAddress();
        unsetDefault.setIsDefault(0);
        unsetDefault.setUpdateTime(LocalDateTime.now());
        userAddressRepository.update(unsetDefault, updateWrapper);
        
        // 设置新的默认地址
        UserAddress setDefault = new UserAddress();
        setDefault.setId(addressId);
        setDefault.setIsDefault(1);
        setDefault.setUpdateTime(LocalDateTime.now());
        userAddressRepository.updateById(setDefault);
    }
}