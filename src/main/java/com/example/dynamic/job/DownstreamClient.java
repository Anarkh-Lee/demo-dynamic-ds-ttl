package com.example.dynamic.job;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * 模拟跨服务调用的 Feign Client。
 * url 指向本机端口，便于在单体应用中复现“上游 -> 下游”的透传链路。
 */
@FeignClient(name = "downstreamClient", url = "${app.downstream.base-url}")
public interface DownstreamClient {

    @GetMapping("/internal/downstream/jobs")
    List<JobRecord> queryJobs();
}
