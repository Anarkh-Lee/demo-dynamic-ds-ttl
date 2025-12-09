package com.example.dynamic.web;

import com.example.dynamic.context.TenantContextHolder;
import com.example.dynamic.job.JobRecord;
import com.example.dynamic.job.JobRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 下游服务接口：读取 TTL，使用动态数据源路由到对应数据库。
 */
@RestController
@RequestMapping("/internal/downstream")
public class DownstreamController {

    private static final Logger log = LoggerFactory.getLogger(DownstreamController.class);

    private final JobRepository jobRepository;

    public DownstreamController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @GetMapping("/jobs")
    public List<JobRecord> listJobs() {
        String cityCode = TenantContextHolder.getCityCode();
        log.info("下游服务：当前租户 = {}，即将查询对应库", cityCode);
        return jobRepository.findAll();
    }
}
