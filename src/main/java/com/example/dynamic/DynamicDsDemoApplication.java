package com.example.dynamic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * 启动类：开启 Feign 与异步支持，便于演示上下文透传与跨服务调用。
 */
@EnableFeignClients
@EnableAsync
@SpringBootApplication
public class DynamicDsDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DynamicDsDemoApplication.class, args);
    }
}
