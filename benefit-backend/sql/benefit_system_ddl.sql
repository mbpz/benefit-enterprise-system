-- 创建数据库
CREATE DATABASE IF NOT EXISTS benefit_system CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE benefit_system;

-- 福利项目表
CREATE TABLE `benefit_project` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `project_name` VARCHAR(100) NOT NULL COMMENT '项目名称',
  `description` TEXT COMMENT '项目描述',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-下线, 1-上线, 2-已结束',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `end_time` DATETIME NOT NULL COMMENT '结束时间',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_status_time (status, start_time, end_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='福利项目表';

-- 商品分类表
CREATE TABLE `product_category` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父级分类ID, 0表示一级分类',
  `sort_order` INT DEFAULT 0 COMMENT '排序序号',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_parent_status (parent_id, status),
  INDEX idx_sort_order (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE `product` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `product_code` VARCHAR(50) NOT NULL UNIQUE COMMENT '商品编码',
  `category_id` BIGINT NOT NULL COMMENT '所属分类ID',
  `price` DECIMAL(10,2) NOT NULL COMMENT '价格(元)',
  `original_price` DECIMAL(10,2) COMMENT '原价(元)',
  `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
  `unit` VARCHAR(20) NOT NULL COMMENT '计量单位',
  `image_url` VARCHAR(500) COMMENT '商品图片URL',
  `description` TEXT COMMENT '商品描述',
  `specification` TEXT COMMENT '规格参数',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-下架, 1-上架',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (category_id) REFERENCES product_category(id),
  INDEX idx_category_status (category_id, status),
  INDEX idx_status (status),
  INDEX idx_product_code (product_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 福利项目商品关联表
CREATE TABLE `project_product` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `project_id` BIGINT NOT NULL COMMENT '福利项目ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `quota_per_user` INT DEFAULT 1 COMMENT '每个用户限购数量',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (project_id) REFERENCES benefit_project(id),
  FOREIGN KEY (product_id) REFERENCES product(id),
  UNIQUE KEY uk_project_product (project_id, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='福利项目商品关联表';

-- 参与员工表
CREATE TABLE `participant` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `project_id` BIGINT NOT NULL COMMENT '福利项目ID',
  `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `department` VARCHAR(100) COMMENT '部门',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-无效, 1-有效',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  FOREIGN KEY (project_id) REFERENCES benefit_project(id),
  UNIQUE KEY uk_project_phone (project_id, phone),
  INDEX idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='参与员工表';

-- 用户地址表
CREATE TABLE `user_address` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `user_openid` VARCHAR(50) NOT NULL COMMENT '微信OpenID',
  `receiver_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
  `phone` VARCHAR(11) NOT NULL COMMENT '联系电话',
  `province` VARCHAR(50) NOT NULL COMMENT '省份',
  `city` VARCHAR(50) NOT NULL COMMENT '城市',
  `district` VARCHAR(50) NOT NULL COMMENT '区县',
  `detail_address` VARCHAR(200) NOT NULL COMMENT '详细地址',
  `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址: 0-否, 1-是',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_user_openid (user_openid),
  INDEX idx_is_default (is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户地址表';

-- 购物车表
CREATE TABLE `cart` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `user_openid` VARCHAR(50) NOT NULL COMMENT '微信OpenID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (product_id) REFERENCES product(id),
  UNIQUE KEY uk_user_product (user_openid, product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 订单表
CREATE TABLE `order` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
  `user_openid` VARCHAR(50) NOT NULL COMMENT '微信OpenID',
  `project_id` BIGINT NOT NULL COMMENT '福利项目ID',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 1-待支付, 2-已支付, 3-已取消, 4-已完成',
  `address_info` JSON COMMENT '收货地址信息(JSON格式)',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `paid_at` TIMESTAMP NULL COMMENT '支付时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  FOREIGN KEY (project_id) REFERENCES benefit_project(id),
  INDEX idx_order_no (order_no),
  INDEX idx_user_status (user_openid, status),
  INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品明细表
CREATE TABLE `order_item` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
  `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
  `quantity` INT NOT NULL COMMENT '数量',
  `subtotal` DECIMAL(10,2) NOT NULL COMMENT '小计金额',
  FOREIGN KEY (order_id) REFERENCES `order`(id),
  FOREIGN KEY (product_id) REFERENCES product(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品明细表';

-- ===========================================
-- 数据库升级脚本 - 为商品表添加新列
-- ===========================================

-- 为商品表添加新列
ALTER TABLE `product` 
ADD COLUMN `product_code` VARCHAR(50) COMMENT '商品编码' AFTER `product_name`,
ADD COLUMN `unit` VARCHAR(20) COMMENT '计量单位' AFTER `stock`,
ADD COLUMN `specification` TEXT COMMENT '规格参数' AFTER `description`;

-- 为新列添加索引
ALTER TABLE `product` 
ADD INDEX idx_product_code (product_code),
ADD INDEX idx_status (status);