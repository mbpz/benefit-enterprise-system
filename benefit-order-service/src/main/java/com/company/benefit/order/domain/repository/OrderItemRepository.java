package com.company.benefit.order.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.order.domain.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单商品仓储接口
 */
@Mapper
public interface OrderItemRepository extends BaseMapper<OrderItem> {
}
