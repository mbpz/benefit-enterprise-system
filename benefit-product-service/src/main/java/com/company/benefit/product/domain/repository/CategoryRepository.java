package com.company.benefit.product.domain.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.product.domain.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分类仓储接口
 */
@Mapper
public interface CategoryRepository extends BaseMapper<Category> {
}
