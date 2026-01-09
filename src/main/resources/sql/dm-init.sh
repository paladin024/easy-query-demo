#!/bin/bash
# ========================================
# 达梦数据库初始化执行脚本
# ========================================

# 达梦数据库连接配置
DM_HOST=localhost
DM_PORT=5236
DM_USER=ins_bus
DM_PASSWORD=Insbus123456!
DM_SCHEMA=ins_bus

# SQL 文件路径
SQL_FILE="$(dirname "$0")/dm-init.sql"

echo "=========================================="
echo "开始初始化达梦数据库..."
echo "主机: $DM_HOST:$DM_PORT"
echo "用户: $DM_USER"
echo "=========================================="

# 检查 disql 工具是否可用
if command -v disql &> /dev/null; then
    echo "使用 disql 执行 SQL..."
    disql $DM_USER/$DM_PASSWORD@$DM_HOST:$DM_PORT <$SQL_FILE
elif command -v dmdba &> /dev/null; then
    echo "使用 dmdba 执行 SQL..."
    dmdba -s $DM_HOST -p $DM_PORT -u $DM_USER -p $DM_PASSWORD -f $SQL_FILE
else
    echo "=========================================="
    echo "错误: 未找到达梦数据库客户端工具"
    echo "=========================================="
    echo ""
    echo "请使用以下方式之一执行 SQL:"
    echo ""
    echo "方式1: 使用达梦管理工具 (DM Management Tool)"
    echo "  1. 打开 DM Management Tool"
    echo "  2. 连接到数据库: $DM_HOST:$DM_PORT"
    echo "  3. 用户名: $DM_USER"
    echo "  4. 密码: $DM_PASSWORD"
    echo "  5. 打开并执行 SQL 文件: $SQL_FILE"
    echo ""
    echo "方式2: 使用 disql 命令行工具"
    echo "  disql $DM_USER/$DM_PASSWORD@$DM_HOST:$DM_PORT"
    echo "  然后输入: start $SQL_FILE"
    echo ""
    echo "方式3: 使用 JDBC 连接"
    echo "  java -cp DmJdbcDriver18.jar dm.sql.runner $SQL_FILE"
    echo ""
    exit 1
fi

echo ""
echo "=========================================="
echo "初始化完成！"
echo "=========================================="
