-- ========================================
-- PostgreSQL
-- 数据库: ins_bus
-- 端口: 5432
-- ========================================

-- 创建数据库（如果不存在）
-- DROP DATABASE IF EXISTS ins_bus;
-- CREATE DATABASE ins_bus;

-- ========================================
-- 表结构创建
-- ========================================

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id VARCHAR(50) PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    age INTEGER,
    balance DECIMAL(10, 2),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 产品表
CREATE TABLE IF NOT EXISTS t_product (
    id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price DECIMAL(10,2) NOT NULL,
    stock INTEGER NOT NULL,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ========================================
-- 数据插入
-- ========================================

-- 插入用户数据（8个用户，不同余额）
INSERT INTO t_user (id, username, email, age, balance, create_time, update_time) VALUES
('1', 'admin', 'admin@example.com', 30, 1000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('2', 'user1', 'user1@example.com', 25, 500.50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('3', 'user2', 'user2@example.com', 28, 750.25, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('4', 'zhangsan', 'zhangsan@example.com', 35, 5000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('5', 'lisi', 'lisi@example.com', 32, 8000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('6', 'wangwu', 'wangwu@example.com', 28, 3000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('7', 'zhaoliu', 'zhaoliu@example.com', 40, 15000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('8', 'qianqi', 'qianqi@example.com', 27, 2500.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- 插入产品数据（10个产品，不同价格）
INSERT INTO t_product (id, name, description, price, stock, create_time, update_time) VALUES
('1', 'iPhone 15', 'Apple iPhone 15 128GB', 5999.00, 100, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('2', 'MacBook Pro', 'Apple MacBook Pro 14寸 M3芯片', 15999.00, 50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('3', 'iPad Air', 'Apple iPad Air M2', 4599.00, 80, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('4', 'AirPods Pro', 'Apple AirPods Pro 2代 USB-C', 1899.00, 200, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('5', 'Apple Watch', 'Apple Watch Series 9 45mm', 3299.00, 150, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('6', 'Magic Keyboard', 'Apple Magic Keyboard', 899.00, 300, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('7', 'Magic Mouse', 'Apple Magic Mouse 2', 599.00, 250, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('8', 'HomePod', 'Apple HomePod mini', 749.00, 180, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('9', 'AirTag', 'AirTag 4个装', 799.00, 500, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10', 'iPhone 15 Pro', 'Apple iPhone 15 Pro 256GB', 8999.00, 120, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
ON CONFLICT (id) DO NOTHING;

-- ========================================
-- 索引创建
-- ========================================

CREATE INDEX IF NOT EXISTS idx_pg_username ON t_user(username);
CREATE INDEX IF NOT EXISTS idx_pg_email ON t_user(email);
CREATE INDEX IF NOT EXISTS idx_pg_age ON t_user(age);
CREATE INDEX IF NOT EXISTS idx_pg_balance ON t_user(balance);
CREATE INDEX IF NOT EXISTS idx_pg_product_name ON t_product(name);
CREATE INDEX IF NOT EXISTS idx_pg_product_price ON t_product(price);
CREATE INDEX IF NOT EXISTS idx_pg_product_stock ON t_product(stock);

-- ========================================
-- 数据验证
-- ========================================

SELECT '✓ PostgreSQL 双表初始化完成！' AS status;
SELECT 't_user' AS table_name, COUNT(*) AS row_count FROM t_user
UNION ALL
SELECT 't_product' AS table_name, COUNT(*) AS row_count FROM t_product;

-- 显示用户余额分布
SELECT id, username, age, balance FROM t_user ORDER BY balance DESC;

-- 显示产品价格分布
SELECT id, name, price, stock FROM t_product ORDER BY price DESC;
