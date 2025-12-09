# 动态数据源 + TTL + Feign Demo

Spring Boot 2.1.6 演示如何在「多租户」场景下，通过 TTL 透传上下文，结合 Feign 跨服务调用与 AbstractRoutingDataSource 动态切库。项目内置两套 H2 内存库（150100/150200）模拟盟市物理隔离，并提供上下游链路方便验证。

## 技术栈
- Spring Boot 2.1.6、Spring Cloud OpenFeign Greenwich.SR2
- H2 内存数据库（多实例模拟租户库）、Druid 连接池
- Alibaba TransmittableThreadLocal（线程池上下文透传）
- Spring Web + Servlet Filter、Async + CompletableFuture

## 场景设计
1. **入口染色**：`TenantContextFilter` 读取 `x-city-code` 写入 `TenantContextHolder` (TTL)，`finally` 清理避免串租。
2. **跨线程/异步**：`AsyncConfig` 用 `TtlExecutors` 包装线程池，`JobService` 使用 `CompletableFuture` 异步调用下游，cityCode 不丢。
3. **跨服务接力**：`FeignContextInterceptor` 从 TTL 取出租户标识，写入下游请求头。
4. **动态路由**：`DynamicRoutingDataSource` 基于 `TenantContextHolder.getCityCode()` 选择真正数据源；`DataSourceConfig` 注册两套 H2 库并暴露 `JdbcTemplate`。
5. **数据准备**：`DataInitializer` 启动建表并灌入两份样例数据，便于直接验证。

## 快速开始
前置：JDK 8+、Maven 3.x。

```bash
mvn spring-boot:run
```

应用默认端口 `8080`，H2 控制台 `/h2-console`（driver: `org.h2.Driver`，url: `jdbc:h2:mem:city_150100` 或 `city_150200`）。

## 验证链路
- **通过 Header 传租户**（包头 150200）  
  ```bash
  curl -H "x-city-code:150200" http://localhost:8080/api/upstream/jobs
  ```

- **通过查询参数传租户**（呼和浩特 150100，覆盖 Header）  
  ```bash
  curl "http://localhost:8080/api/upstream/jobs?cityCode=150100"
  ```

预期：返回体中的 `cityCode` 与请求一致，`data` 列表里的 `city_name`、`company` 会随租户变化；多次请求不会串库，因为 Filter 会在 `finally` 中清理 TTL。

示例响应（150200）：
```json
{
  "cityCode": "150200",
  "size": 3,
  "data": [
    {
      "id": 1,
      "cityCode": "150200",
      "cityName": "包头",
      "title": "Java 开发工程师",
      "company": "包头 人才公司"
    },
    ...
  ]
}
```

## 关键代码位置
- 入口 Filter：`src/main/java/com/example/dynamic/web/TenantContextFilter.java`
- TTL 上下文：`src/main/java/com/example/dynamic/context/TenantContextHolder.java`
- 异步线程池 (TTL 包装)：`src/main/java/com/example/dynamic/config/AsyncConfig.java`
- Feign 透传租户：`src/main/java/com/example/dynamic/config/FeignContextInterceptor.java`
- 动态数据源路由：`src/main/java/com/example/dynamic/datasource/DynamicRoutingDataSource.java`
- 数据源声明与默认路由：`src/main/java/com/example/dynamic/config/DataSourceConfig.java`
- 上/下游链路与示例 API：`src/main/java/com/example/dynamic/web/UpstreamController.java`, `src/main/java/com/example/dynamic/web/DownstreamController.java`
- 启动建表与样例数据：`src/main/java/com/example/dynamic/boot/DataInitializer.java`
- 自定义配置示例：`src/main/resources/application.yml`

## 目录速览
- `src/main/java/com/example/dynamic/`：业务代码（上下文、配置、数据源、业务、Web 层）
- `src/main/resources/application.yml`：端口、H2、多数据源与 Feign 自调用配置
- `ARTICLE_IMPLEMENTATION.md`：与设计要点对应关系说明（中文）

## 常见问题
- **未携带 `x-city-code` 会怎样？** 使用默认租户 `150100`，便于开箱即用。
- **可以改成真实数据库吗？** 可以在 `app.datasource.*` 改成 MySQL/Oracle 等连接串，并调整 `DataSourceConfig` 的连接池参数。
- **为何 Feign 指向本机？** 便于单体内模拟“上游 -> 下游”链路，若要拆分为独立服务，改成服务发现或真实下游地址即可。
