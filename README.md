# spring-boot-auto-mock-starter

联调 mock 的故障模拟层。cc-mock/mockapi 只能生成数据，这个 starter 能让 mock 数据会抖、会挂、会超时。面向联调场景，不是混沌工程。

## 它解决什么问题

联调时，mock 服务返回的数据往往"太完美"：永远秒回、永远 200。这让你很难验证客户端在慢响应、超时、服务端错误下的表现。本 starter 在 mock 请求链路上加一层可控的故障注入：按概率让请求变慢、失败，用来驱动联调中的异常分支。

## 功能

- **延迟注入**：按概率对请求执行 `Thread.sleep`，时长在 `min-ms` 与 `max-ms` 之间随机。
- **错误注入**：按概率设置 HTTP 状态码并中断请求（返回 `false`，请求不再往下走）。
- **总开关 + 各功能独立开关**：默认全部关闭，只在需要的环境显式打开。

## 配置属性

| 属性 | 类型 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `auto-mock.enabled` | `boolean` | `false` | 总开关；为 `true` 时自动配置才会加载 |
| `auto-mock.delay.enabled` | `boolean` | `false` | 延迟注入开关 |
| `auto-mock.delay.rate` | `double` | `0.0` | 延迟概率，范围 0～1；`0` 永不触发，`1` 每次触发 |
| `auto-mock.delay.min-ms` | `int` | `0` | 延迟下限（毫秒） |
| `auto-mock.delay.max-ms` | `int` | `1000` | 延迟上限（毫秒） |
| `auto-mock.error.enabled` | `boolean` | `false` | 错误注入开关 |
| `auto-mock.error.rate` | `double` | `0.0` | 错误概率，范围 0～1；`0` 永不触发，`1` 每次触发 |
| `auto-mock.error.status-code` | `int` | `500` | 注入的 HTTP 状态码 |

## 快速开始

1. 引入 starter（以 Maven 为例）：

```xml
<dependency>
    <groupId>io.github.pengshuodev</groupId>
    <artifactId>auto-mock-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

2. 只在联调环境（例如 `application-dev.yml`）打开开关：

```yaml
auto-mock:
  enabled: true
  delay:
    enabled: true
    rate: 0.3
    min-ms: 200
    max-ms: 1500
  error:
    enabled: true
    rate: 0.1
    status-code: 503
```

3. 启动应用。所有经过 Spring MVC 的请求都会按上面的概率被延迟或打断，用来验证客户端的慢响应、超时和错误分支。

> 生产环境请保持 `auto-mock.enabled=false`（默认值），或者干脆不要引入本 starter。

## 工作原理

- `AutoMockAutoConfiguration` 通过 `@ConditionalOnProperty(prefix = "auto-mock", name = "enabled", havingValue = "true")` 控制总开关。
- `DelayInterceptor` 与 `ErrorInterceptor` 实现 `HandlerInterceptor`，分别由各自的 `enabled` 属性控制，并由 `WebMvcConfigurer` 注册到 `/**`。
- 概率判断基于 `ThreadLocalRandom.current().nextDouble()`；延迟时长在 `[min-ms, max-ms]` 区间内均匀随机。

## 构建

```bash
mvn clean test
```

要求 JDK 21 与 Spring Boot 3.x。

## 许可证

Apache License 2.0，详见 [LICENSE](LICENSE)。
