package com.company.benefit.modules.wechat.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.modules.wechat.domain.entity.WechatUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 微信用户仓储接口
 */
@Mapper
public interface WechatUserRepository extends BaseMapper<WechatUser> {
    
    /**
     * 根据openid查找用户
     */
    WechatUser findByOpenid(@Param("openid") String openid);
    
    /**
     * 根据unionid查找用户
     */
    WechatUser findByUnionid(@Param("unionid") String unionid);
}
