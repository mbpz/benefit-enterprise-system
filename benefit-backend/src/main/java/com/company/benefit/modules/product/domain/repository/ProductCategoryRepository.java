package com.company.benefit.modules.product.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.modules.product.domain.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类仓储接口
 */
@Mapper
public interface ProductCategoryRepository extends BaseMapper<ProductCategory> {
}
