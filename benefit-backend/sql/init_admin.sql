-- 管理员表
CREATE TABLE `admin_user` (
  `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
  `password` VARCHAR(100) NOT NULL COMMENT '加密密码',
  `real_name` VARCHAR(50) COMMENT '真实姓名',
  `role` VARCHAR(20) DEFAULT 'OPERATOR' COMMENT '角色',
  `status` TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_username (username),
  INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员用户表';

-- 插入默认管理员（密码需BCrypt加密）
INSERT INTO `admin_user` (`username`, `password`, `real_name`, `role`, `status`) VALUES 
('admin', '$2a$10$vQsYyVvZ6xLz9XkKgGdPcOjWqU5uMfRbT3mJtE9h6pI5iH2N6e7oO', '系统管理员', 'ADMIN', 1);

-- 添加索引（如果未存在）
ALTER TABLE benefit_project ADD INDEX IF NOT EXISTS idx_status_time (status, start_time, end_time);
ALTER TABLE product ADD INDEX IF NOT EXISTS idx_category_status (category_id, status);
ALTER TABLE participant ADD INDEX IF NOT EXISTS idx_phone (phone);
