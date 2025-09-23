package com.company.benefit.modules.user.domain.service;

import com.company.benefit.modules.user.domain.entity.AdminUser;
import com.company.benefit.modules.user.domain.entity.UserAddress;

/**
 * 用户领域服务
 * 处理跨实体的业务逻辑
 */
public interface UserDomainService {
    
    /**
     * 验证用户登录
     */
    boolean validateUserLogin(AdminUser user, String password);
    
    /**
     * 设置默认地址
     */
    void setDefaultAddress(UserAddress address);
    
    /**
     * 验证地址信息完整性
     */
    boolean validateAddress(UserAddress address);
}
