-- 初始化商品分类数据
USE benefit_system;

-- 插入一级分类
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES 
('电子产品', 0, 1, 1, NOW(), NOW()),
('生活用品', 0, 2, 1, NOW(), NOW()),
('食品饮料', 0, 3, 1, NOW(), NOW()),
('服装配饰', 0, 4, 1, NOW(), NOW()),
('家居用品', 0, 5, 1, NOW(), NOW());

-- 插入二级分类 - 电子产品
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES 
('手机数码', 1, 1, 1, NOW(), NOW()),
('电脑办公', 1, 2, 1, NOW(), NOW()),
('家用电器', 1, 3, 1, NOW(), NOW());

-- 插入二级分类 - 生活用品
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES 
('洗护用品', 2, 1, 1, NOW(), NOW()),
('清洁用品', 2, 2, 1, NOW(), NOW()),
('个人护理', 2, 3, 1, NOW(), NOW());

-- 插入二级分类 - 食品饮料
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES 
('休闲零食', 3, 1, 1, NOW(), NOW()),
('饮料茶水', 3, 2, 1, NOW(), NOW()),
('生鲜食品', 3, 3, 1, NOW(), NOW());

-- 插入二级分类 - 服装配饰
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES 
('男装', 4, 1, 1, NOW(), NOW()),
('女装', 4, 2, 1, NOW(), NOW()),
('配饰', 4, 3, 1, NOW(), NOW());

-- 插入二级分类 - 家居用品
INSERT INTO `product_category` (`category_name`, `parent_id`, `sort_order`, `status`, `created_at`, `updated_at`) VALUES 
('厨房用品', 5, 1, 1, NOW(), NOW()),
('床上用品', 5, 2, 1, NOW(), NOW()),
('装饰用品', 5, 3, 1, NOW(), NOW());

-- 查询插入的分类数据
SELECT * FROM product_category ORDER BY parent_id, sort_order;
