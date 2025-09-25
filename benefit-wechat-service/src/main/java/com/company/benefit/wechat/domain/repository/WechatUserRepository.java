package com.company.benefit.wechat.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.wechat.domain.entity.WechatUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 微信用户仓储接口
 */
@Mapper
public interface WechatUserRepository extends BaseMapper<WechatUser> {
    
    /**
     * 根据OpenID查找微信用户
     */
    WechatUser findByOpenId(String openId);
}
