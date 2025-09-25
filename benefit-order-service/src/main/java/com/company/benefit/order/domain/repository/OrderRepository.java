package com.company.benefit.order.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.order.domain.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单仓储接口
 */
@Mapper
public interface OrderRepository extends BaseMapper<Order> {
}
