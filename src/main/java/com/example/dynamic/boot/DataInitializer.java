package com.example.dynamic.boot;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;

/**
 * 启动时初始化两套 H2 库的示例表和数据，模拟不同盟市的物理隔离。
 */
@Component
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final DataSource city150100DataSource;
    private final DataSource city150200DataSource;

    public DataInitializer(@Qualifier("city150100DataSource") DataSource city150100DataSource,
                           @Qualifier("city150200DataSource") DataSource city150200DataSource) {
        this.city150100DataSource = city150100DataSource;
        this.city150200DataSource = city150200DataSource;
    }

    @PostConstruct
    public void init() {
        // 启动阶段准备好两套库的表结构与样例数据
        prepareCityData(city150100DataSource, "150100", "呼和浩特");
        prepareCityData(city150200DataSource, "150200", "包头");
    }

    private void prepareCityData(DataSource dataSource, String cityCode, String cityName) {
        JdbcTemplate template = new JdbcTemplate(dataSource);
        template.execute("CREATE TABLE IF NOT EXISTS jobs (" +
                "id IDENTITY PRIMARY KEY, " +
                "city_code VARCHAR(20), " +
                "city_name VARCHAR(50), " +
                "title VARCHAR(100), " +
                "company VARCHAR(100)" +
                ")");
        // 清空旧数据，方便反复启动演示
        template.update("DELETE FROM jobs");
        template.update("INSERT INTO jobs(city_code, city_name, title, company) VALUES (?,?,?,?)",
                cityCode, cityName, "Java 开发工程师", cityName + " 人才公司");
        template.update("INSERT INTO jobs(city_code, city_name, title, company) VALUES (?,?,?,?)",
                cityCode, cityName, "大数据开发", cityName + " 大数据中心");
        template.update("INSERT INTO jobs(city_code, city_name, title, company) VALUES (?,?,?,?)",
                cityCode, cityName, "运维工程师", cityName + " 国资运营");
        log.info("初始化城市 {}({}) 样例数据完成", cityName, cityCode);
    }
}
