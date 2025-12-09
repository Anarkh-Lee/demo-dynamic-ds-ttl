package com.example.dynamic.config;

import com.alibaba.ttl.threadpool.TtlExecutors;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 线程池配置：使用 TtlExecutors 包装，确保线程池复用下上下文不会丢失。
 */
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    @Override
    @Bean("ttlExecutor")
    public Executor getAsyncExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("ttl-exec-");
        executor.initialize();
        // 核心：包装线程池，启用 Capture-Replay-Restore 流程
        return TtlExecutors.getTtlExecutor(executor);
    }
}
