package com.company.benefit.modules.wechat.domain.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 微信用户实体
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("wechat_user")
public class WechatUser {
    
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    private String openid;
    
    private String unionid;
    
    private String nickname;
    
    private String avatar;
    
    private Integer gender;
    
    private String country;
    
    private String province;
    
    private String city;
    
    private String language;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    /**
     * 检查是否为新用户
     */
    public boolean isNewUser() {
        return id == null;
    }
    
    /**
     * 更新用户信息
     */
    public void updateUserInfo(String nickname, String avatar, Integer gender, 
                              String country, String province, String city) {
        this.nickname = nickname;
        this.avatar = avatar;
        this.gender = gender;
        this.country = country;
        this.province = province;
        this.city = city;
        this.updatedAt = LocalDateTime.now();
    }
}
