package com.company.benefit.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体
 */
@Data
@TableName("order")
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String orderNo;
    private String userOpenid;
    private Long projectId;
    private BigDecimal totalAmount;
    private Integer status; // 1-待支付, 2-已支付, 3-已取消, 4-已完成
    private String addressInfo; // JSON格式的收货地址
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    private LocalDateTime paidAt; // 支付时间
}