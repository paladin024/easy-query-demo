-- ========================================
-- 达梦数据库初始化脚本
-- 创建产品表并插入测试数据
-- ========================================

-- 删除已存在的表（如果存在）
DROP TABLE IF EXISTS T_PRODUCT;

-- 创建产品表
CREATE TABLE T_PRODUCT (
    ID VARCHAR(50) PRIMARY KEY,
    NAME VARCHAR(100) NOT NULL,
    DESCRIPTION VARCHAR(500),
    PRICE DECIMAL(10,2) NOT NULL,
    STOCK INTEGER NOT NULL,
    CREATE_TIME TIMESTAMP NOT NULL,
    UPDATE_TIME TIMESTAMP NOT NULL
);

-- 插入测试数据
INSERT INTO T_PRODUCT (ID, NAME, DESCRIPTION, PRICE, STOCK, CREATE_TIME, UPDATE_TIME) VALUES
('1', '笔记本电脑', '高性能商务笔记本，16GB内存，512GB固态硬盘', 5999.00, 50, SYSDATE, SYSDATE),
('2', '无线鼠标', '人体工学设计，2.4G无线连接', 89.00, 200, SYSDATE, SYSDATE),
('3', '机械键盘', '青轴机械键盘，RGB背光', 299.00, 100, SYSDATE, SYSDATE),
('4', '显示器', '27英寸4K高清显示器，IPS面板', 2499.00, 30, SYSDATE, SYSDATE),
('5', '耳机', '降噪蓝牙耳机，30小时续航', 399.00, 80, SYSDATE, SYSDATE),
('6', 'U盘', '128GB USB3.0高速U盘', 79.00, 500, SYSDATE, SYSDATE),
('7', '移动硬盘', '2TB移动硬盘，USB3.1接口', 499.00, 60, SYSDATE, SYSDATE),
('8', '路由器', '千兆双频路由器，WiFi6', 199.00, 150, SYSDATE, SYSDATE);

-- 查询验证
SELECT * FROM T_PRODUCT;

COMMIT;
