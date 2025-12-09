package com.example.dynamic.web;

import com.example.dynamic.context.TenantContextHolder;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * Web Filter：在请求入口阶段读取 Header，并写入 TTL，上下文在 finally 中清理。
 * 说明：Filter 位于调用链最前，可覆盖 Controller/Interceptor/AOP 等场景。
 */
public class TenantContextFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String cityFromHeader = httpRequest.getHeader(TenantContextHolder.HEADER_CITY_CODE);
        // 如果 Header 缺失，走默认租户，保证 demo 可直接运行
        TenantContextHolder.setCityCode(cityFromHeader != null ? cityFromHeader : TenantContextHolder.DEFAULT_CITY);
        try {
            chain.doFilter(request, response);
        } finally {
            // 必须清理，避免线程复用导致串租
            TenantContextHolder.clear();
        }
    }
}
