package com.company.benefit.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.model.ProductCategory;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类数据访问接口
 */
@Mapper
public interface ProductCategoryRepository extends BaseMapper<ProductCategory> {
    
    /**
     * 获取分类树结构
     */
    List<ProductCategory> selectCategoryTree();
    
    /**
     * 根据父分类ID获取子分类
     */
    List<ProductCategory> selectByParentId(@Param("parentId") Long parentId);
}