package com.example.dynamic.web;

import com.example.dynamic.context.TenantContextHolder;
import com.example.dynamic.job.JobRecord;
import com.example.dynamic.job.JobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * 上游入口 API：模拟网关后的业务服务。
 * 可以通过 Header 或请求参数指定 cityCode，随后通过 Feign 异步调用下游。
 */
@RestController
@RequestMapping("/api/upstream")
public class UpstreamController {

    private static final Logger log = LoggerFactory.getLogger(UpstreamController.class);

    private final JobService jobService;

    public UpstreamController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/jobs")
    public Map<String, Object> listJobs(@RequestHeader(value = TenantContextHolder.HEADER_CITY_CODE, required = false) String headerCity,
                                        @RequestParam(value = "cityCode", required = false) String cityCodeParam) throws ExecutionException, InterruptedException {
        // 支持通过 query 参数覆盖 Header，方便本地调试
        String cityCode = StringUtils.hasText(cityCodeParam) ? cityCodeParam : headerCity;
        if (StringUtils.hasText(cityCode)) {
            TenantContextHolder.setCityCode(cityCode);
        }
        log.info("上游收到请求，租户 = {}", TenantContextHolder.getCityCode());
        List<JobRecord> data = jobService.fetchJobsAsync().get();
        Map<String, Object> resp = new HashMap<>(4);
        resp.put("cityCode", TenantContextHolder.getCityCode());
        resp.put("size", data.size());
        resp.put("data", data);
        return resp;
    }
}
