-- ========================================
-- 达梦数据库
-- 数据库: ins_bus
-- 端口: 5236
-- ========================================

-- ========================================
-- 表结构创建
-- ========================================

-- 用户表
CREATE TABLE IF NOT EXISTS T_USER (
    ID VARCHAR(50) PRIMARY KEY,
    USERNAME VARCHAR(100) NOT NULL,
    EMAIL VARCHAR(100),
    AGE INTEGER,
    BALANCE DECIMAL(10, 2),
    CREATE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 产品表
CREATE TABLE IF NOT EXISTS T_PRODUCT (
    ID VARCHAR(50) PRIMARY KEY,
    NAME VARCHAR(100) NOT NULL,
    DESCRIPTION VARCHAR(500),
    PRICE DECIMAL(10,2) NOT NULL,
    STOCK INTEGER NOT NULL,
    CREATE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPDATE_TIME TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ========================================
-- 数据插入
-- ========================================

-- 插入用户数据（与PostgreSQL相同的数据，余额略有不同以示区别）
INSERT INTO T_USER (ID, USERNAME, EMAIL, AGE, BALANCE, CREATE_TIME, UPDATE_TIME) VALUES
('1', 'admin', 'admin@example.com', 30, 1000.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('2', 'user1', 'user1@example.com', 25, 500.50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('3', 'user2', 'user2@example.com', 28, 750.25, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('4', 'zhangsan', 'zhangsan@example.com', 35, 5009.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('5', 'lisi', 'lisi@example.com', 32, 8001.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('6', 'wangwu', 'wangwu@example.com', 28, 3001.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('7', 'zhaoliu', 'zhaoliu@example.com', 40, 15001.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('8', 'qianqi', 'qianqi@example.com', 27, 2501.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 插入产品数据（与PostgreSQL相同的数据）
INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES
('1', 'iPhone 15', 'Apple iPhone 15 128GB', 5999.00, 100, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('2', 'MacBook Pro', 'Apple MacBook Pro 14寸 M3芯片', 15999.00, 50, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('3', 'iPad Air', 'Apple iPad Air M2', 4599.00, 80, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('4', 'AirPods Pro', 'Apple AirPods Pro 2代 USB-C', 1899.00, 200, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('5', 'Apple Watch', 'Apple Watch Series 9 45mm', 3299.00, 150, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('6', 'Magic Keyboard', 'Apple Magic Keyboard', 899.00, 300, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('7', 'Magic Mouse', 'Apple Magic Mouse 2', 599.00, 250, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('8', 'HomePod', 'Apple HomePod mini', 749.00, 180, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('9', 'AirTag', 'AirTag 4个装', 799.00, 500, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('10', 'iPhone 15 Pro', 'Apple iPhone 15 Pro 256GB', 8999.00, 120, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- ========================================
-- 索引创建
-- ========================================

CREATE INDEX IF NOT EXISTS idx_dm_username ON T_USER(USERNAME);
CREATE INDEX IF NOT EXISTS idx_dm_email ON T_USER(EMAIL);
CREATE INDEX IF NOT EXISTS idx_dm_age ON T_USER(AGE);
CREATE INDEX IF NOT EXISTS idx_dm_balance ON T_USER(BALANCE);
CREATE INDEX IF NOT EXISTS idx_dm_product_name ON T_PRODUCT(NAME);
CREATE INDEX IF NOT EXISTS idx_dm_product_price ON T_PRODUCT(PRICE);
CREATE INDEX IF NOT EXISTS idx_dm_product_stock ON T_PRODUCT(STOCK);

-- ========================================
-- 数据验证
-- ========================================

SELECT '✓ 达梦数据库 双表初始化完成！' AS status FROM DUAL;
SELECT 'T_USER' AS table_name, COUNT(*) AS row_count FROM T_USER
UNION ALL
SELECT 'T_PRODUCT' AS table_name, COUNT(*) AS row_count FROM T_PRODUCT;

-- 显示用户余额分布
SELECT ID, USERNAME, AGE, BALANCE FROM T_USER ORDER BY BALANCE DESC;

-- 显示产品价格分布
SELECT ID, NAME, PRICE, STOCK FROM T_PRODUCT ORDER BY PRICE DESC;
