package com.example.dynamic.context;

import com.alibaba.ttl.TransmittableThreadLocal;
import org.springframework.util.StringUtils;

/**
 * 负责保存当前请求关联的“盟市/租户”信息。
 * 使用 TTL (TransmittableThreadLocal) 确保在线程池/异步调用中也能正确透传。
 */
public final class TenantContextHolder {

    /** 自定义 Header 名称，网关或上游服务会写入该标识。 */
    public static final String HEADER_CITY_CODE = "x-city-code";

    /** 默认租户编码，便于未携带 Header 时仍可运行示例。 */
    public static final String DEFAULT_CITY = "150100";

    /**
     * TTL 保存上下文，保证线程池复用时也能携带正确的 cityCode。
     */
    private static final TransmittableThreadLocal<String> CITY_TTL = new TransmittableThreadLocal<>();

    private TenantContextHolder() {
    }

    /**
     * 写入当前请求的城市编码。
     */
    public static void setCityCode(String cityCode) {
        if (StringUtils.hasText(cityCode)) {
            CITY_TTL.set(cityCode);
        }
    }

    /**
     * 读取上下文中的城市编码。
     */
    public static String getCityCode() {
        String cityCode = CITY_TTL.get();
        if (!StringUtils.hasText(cityCode)) {
            return DEFAULT_CITY;
        }
        return cityCode;
    }

    /**
     * 清理上下文，防止线程复用导致串租。
     */
    public static void clear() {
        CITY_TTL.remove();
    }
}
