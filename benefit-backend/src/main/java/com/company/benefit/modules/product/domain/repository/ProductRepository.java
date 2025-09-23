package com.company.benefit.modules.product.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.modules.product.domain.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品仓储接口
 */
@Mapper
public interface ProductRepository extends BaseMapper<Product> {
}
