package com.example.dynamic.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * 上游业务层：通过异步线程池 + Feign 调用下游接口，演示 TTL 在线程池中的传递。
 */
@Service
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    private final DownstreamClient downstreamClient;
    private final Executor ttlExecutor;

    public JobService(DownstreamClient downstreamClient, Executor ttlExecutor) {
        this.downstreamClient = downstreamClient;
        this.ttlExecutor = ttlExecutor;
    }

    public CompletableFuture<List<JobRecord>> fetchJobsAsync() {
        log.info("上游服务：准备通过 Feign 调用下游查询职位列表");
        // CompletableFuture 搭配 TTL 线程池，确保 cityCode 不丢失
        return CompletableFuture.supplyAsync(downstreamClient::queryJobs, ttlExecutor);
    }
}
