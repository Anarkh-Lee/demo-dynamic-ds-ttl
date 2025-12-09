package com.example.dynamic.job;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * 使用 JdbcTemplate 访问数据库，依赖 AbstractRoutingDataSource 进行动态路由。
 */
@Repository
public class JobRepository {

    private final JdbcTemplate jdbcTemplate;

    public JobRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<JobRecord> findAll() {
        return jdbcTemplate.query("SELECT id, city_code, city_name, title, company FROM jobs", new JobRowMapper());
    }

    /**
     * 简单 RowMapper，将结果集映射为 DTO。
     */
    private static class JobRowMapper implements RowMapper<JobRecord> {
        @Override
        public JobRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new JobRecord(
                    rs.getLong("id"),
                    rs.getString("city_code"),
                    rs.getString("city_name"),
                    rs.getString("title"),
                    rs.getString("company")
            );
        }
    }
}
