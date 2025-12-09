package com.example.dynamic.datasource;

import com.example.dynamic.context.TenantContextHolder;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

/**
 * 动态数据源：根据当前线程 TTL 中的城市编码选择真正的物理数据源。
 */
public class DynamicRoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        // 关键钩子：AbstractRoutingDataSource 会在获取连接前调用此方法
        return TenantContextHolder.getCityCode();
    }
}
