package com.company.benefit.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.company.benefit.model.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductRepository extends BaseMapper<Product> {
    
    /**
     * 统计符合条件的商品数量
     */
    default int count(QueryWrapper<Product> queryWrapper) {
        return Math.toIntExact(selectCount(queryWrapper));
    }
}
