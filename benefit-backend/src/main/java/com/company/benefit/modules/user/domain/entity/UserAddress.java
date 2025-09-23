package com.company.benefit.modules.user.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户地址实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user_address")
public class UserAddress {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private String name;
    
    private String phone;
    
    private String province;
    
    private String city;
    
    private String district;
    
    private String address;
    
    private String zipCode;
    
    private Integer isDefault;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    /**
     * 设置为默认地址
     */
    public void setAsDefault() {
        this.isDefault = 1;
        this.updateTime = LocalDateTime.now();
    }
    
    /**
     * 取消默认地址
     */
    public void unsetDefault() {
        this.isDefault = 0;
        this.updateTime = LocalDateTime.now();
    }
    
    /**
     * 获取完整地址
     */
    public String getFullAddress() {
        return province + city + district + address;
    }
}
