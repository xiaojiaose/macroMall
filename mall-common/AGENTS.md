# mall-common — 公共模块

## OVERVIEW

所有模块的共享依赖。提供统一 API 响应格式、全局异常处理、Swagger 基类、日志配置。不可独立运行。

## STRUCTURE

```
src/main/java/com/macro/mall/common/
├── api/            # CommonResult<T>, CommonPage<T>, IErrorCode, ResultCode
├── config/         # BaseSwaggerConfig (Swagger基类)
├── domain/         # SwaggerProperties
├── exception/      # ApiException, GlobalExceptionHandler, Asserts
├── log/            # WebLogAspect（Controller 请求日志 AOP）
└── service/        # RedisService（通用 Redis 操作封装）
src/main/resources/
└── logback-spring.xml  # 全局日志配置（ELK 4路 appender）
```

## KEY CONTRACTS

| 类 | 用途 | 使用方式 |
|---|------|---------|
| `CommonResult<T>` | 统一 API 返回 | `CommonResult.success(data)` / `CommonResult.failed(msg)` |
| `CommonPage<T>` | 分页包装 | `CommonPage.restPage(pageInfo)` |
| `IErrorCode` | 错误码接口 | 实现此接口扩展业务错误码 |
| `ResultCode` | 内置错误码枚举 | SUCCESS / FAILED / VALIDATE_FAILED / UNAUTHORIZED / FORBIDDEN |
| `Asserts` | 断言工具 | `Asserts.fail("message")` 抛出 `ApiException` |
| `GlobalExceptionHandler` | 全局异常拦截 | `@ControllerAdvice`，自动处理 `ApiException` |
| `BaseSwaggerConfig` | Swagger 基类 | 子模块继承并提供 `SwaggerProperties` |
| `WebLogAspect` | 请求日志 AOP | 自动切入所有 Controller，输出到 LOG_STASH_RECORD |
| `RedisService` | Redis 操作封装 | 通用 CRUD，各模块注入使用 |

## ANTI-PATTERNS

- 不要在其他模块重复定义返回格式 — 统一用 `CommonResult`
- 不要绕过 `GlobalExceptionHandler` 自行 try-catch 返回错误 — 抛 `ApiException`
- 扩展错误码实现 `IErrorCode`，不要修改 `ResultCode`
