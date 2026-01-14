package com.demo.easyquery.config.datasource;

/**
 * 动态数据源上下文持有者
 * 使用 ThreadLocal 存储当前线程的数据源类型
 */
public class DataSourceContextHolder {

    private static final ThreadLocal<DataSourceType> CONTEXT_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前线程的数据源类型
     */
    public static void setDataSourceType(DataSourceType dataSourceType) {
        if (dataSourceType == null) {
            CONTEXT_HOLDER.remove();
        } else {
            CONTEXT_HOLDER.set(dataSourceType);
        }
    }

    /**
     * 获取当前线程的数据源类型
     */
    public static DataSourceType getDataSourceType() {
        DataSourceType dataSourceType = CONTEXT_HOLDER.get();
        return dataSourceType == null ? DataSourceType.PRIMARY : dataSourceType;
    }

    /**
     * 清除当前线程的数据源类型
     */
    public static void clearDataSourceType() {
        CONTEXT_HOLDER.remove();
    }

    /**
     * 根据代码设置数据源类型
     */
    public static void setDataSourceType(String code) {
        setDataSourceType(DataSourceType.fromCode(code));
    }
}
