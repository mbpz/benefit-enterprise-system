package com.company.benefit.service;

import com.company.benefit.model.UserAddress;

import java.util.List;

public interface UserAddressService {
    List<UserAddress> getUserAddresses(String userId);
    List<UserAddress> getAddressList(String userId); // 别名方法
    
    UserAddress createAddress(UserAddress address);
    UserAddress addAddress(String userId, UserAddress address); // 重载方法
    
    UserAddress updateAddress(UserAddress address);
    UserAddress updateAddress(String userId, Long addressId, UserAddress address); // 重载方法
    
    void deleteAddress(Long addressId);
    void deleteAddress(String userId, Long addressId); // 重载方法
    
    UserAddress getDefaultAddress(String userId);
    
    void setDefaultAddress(String userId, Long addressId);
}
