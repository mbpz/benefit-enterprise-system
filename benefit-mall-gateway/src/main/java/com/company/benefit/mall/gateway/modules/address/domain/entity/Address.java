package com.company.benefit.mall.gateway.modules.address.domain.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收货地址领域实体
 */
@Data
public class Address {
    
    private Long id;
    
    private Long userId;
    
    private String receiverName;
    
    private String receiverPhone;
    
    private String province;
    
    private String city;
    
    private String district;
    
    private String detailAddress;
    
    private String fullAddress;
    
    private Integer isDefault; // 0:非默认, 1:默认
    
    private String postalCode;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 构建完整地址
     */
    public void buildFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (province != null) sb.append(province);
        if (city != null) sb.append(city);
        if (district != null) sb.append(district);
        if (detailAddress != null) sb.append(detailAddress);
        fullAddress = sb.toString();
    }
    
    /**
     * 判断是否为默认地址
     */
    public boolean isDefault() {
        return isDefault != null && isDefault == 1;
    }
    
    /**
     * 设置为默认地址
     */
    public void setAsDefault() {
        this.isDefault = 1;
    }
    
    /**
     * 取消默认地址
     */
    public void unsetDefault() {
        this.isDefault = 0;
    }
    
    /**
     * 验证地址信息
     */
    public boolean validate() {
        if (receiverName == null || receiverName.trim().isEmpty()) {
            return false;
        }
        if (receiverPhone == null || receiverPhone.trim().isEmpty()) {
            return false;
        }
        if (detailAddress == null || detailAddress.trim().isEmpty()) {
            return false;
        }
        return true;
    }
    
    /**
     * 获取地址摘要
     */
    public String getAddressSummary() {
        if (fullAddress != null && fullAddress.length() > 20) {
            return fullAddress.substring(0, 20) + "...";
        }
        return fullAddress;
    }
}
