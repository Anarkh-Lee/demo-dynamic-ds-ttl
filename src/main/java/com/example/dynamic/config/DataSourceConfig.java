package com.example.dynamic.config;

import com.example.dynamic.datasource.DynamicRoutingDataSource;
import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 多数据源配置：声明两个 H2 内存库，并通过 AbstractRoutingDataSource 做动态路由。
 */
@Configuration
public class DataSourceConfig {

    @Bean
    @Primary
    @ConfigurationProperties("app.datasource.city150100")
    public DataSourceProperties city150100Properties() {
        return new DataSourceProperties();
    }

    @Bean
    @ConfigurationProperties("app.datasource.city150200")
    public DataSourceProperties city150200Properties() {
        return new DataSourceProperties();
    }

    @Bean(name = "city150100DataSource")
    public DataSource city150100DataSource(@Qualifier("city150100Properties") DataSourceProperties properties) {
        return buildDruid(properties);
    }

    @Bean(name = "city150200DataSource")
    public DataSource city150200DataSource(@Qualifier("city150200Properties") DataSourceProperties properties) {
        return buildDruid(properties);
    }

    @Bean
    @Primary
    public DataSource routingDataSource(@Qualifier("city150100DataSource") DataSource city150100,
                                        @Qualifier("city150200DataSource") DataSource city150200) {
        Map<Object, Object> targetDataSources = new HashMap<>(4);
        targetDataSources.put("150100", city150100);
        targetDataSources.put("150200", city150200);

        DynamicRoutingDataSource routingDataSource = new DynamicRoutingDataSource();
        routingDataSource.setTargetDataSources(targetDataSources);
        routingDataSource.setDefaultTargetDataSource(city150100);
        routingDataSource.afterPropertiesSet();
        return routingDataSource;
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource routingDataSource) {
        // JdbcTemplate 将基于动态数据源，在运行时自动切换到对应的物理库
        return new JdbcTemplate(routingDataSource);
    }

    /**
     * 使用 Druid 作为连接池，设置最小空闲与最大连接数，避免多租户场景空闲连接过多。
     */
    private DataSource buildDruid(DataSourceProperties properties) {
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(properties.getUrl());
        ds.setUsername(properties.getUsername());
        ds.setPassword(properties.getPassword());
        ds.setDriverClassName(properties.getDriverClassName());
        ds.setInitialSize(1);     // 初始连接数
        ds.setMinIdle(1);         // 最小空闲连接，防止多租户连接暴涨
        ds.setMaxActive(5);       // 最大活跃连接
        ds.setMaxWait(60000);
        ds.setTimeBetweenEvictionRunsMillis(30000);
        ds.setMinEvictableIdleTimeMillis(300000);
        ds.setValidationQuery("SELECT 1");
        ds.setTestWhileIdle(true);
        ds.setTestOnBorrow(false);
        ds.setTestOnReturn(false);
        return ds;
    }
}
