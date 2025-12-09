package com.example.dynamic.config;

import com.example.dynamic.context.TenantContextHolder;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Feign 拦截器：从 TTL 中取出租户信息，写入下游请求 Header，完成“跨服务接力”。
 */
@Configuration
public class FeignContextInterceptor implements RequestInterceptor {

    @Override
    public void apply(RequestTemplate template) {
        String cityCode = TenantContextHolder.getCityCode();
        if (StringUtils.hasText(cityCode)) {
            template.header(TenantContextHolder.HEADER_CITY_CODE, cityCode);
        }
    }
}
