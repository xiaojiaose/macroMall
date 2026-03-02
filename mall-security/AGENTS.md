# mall-security — 安全公共模块

## OVERVIEW

Spring Security + JWT 认证授权的共享模块。mall-admin 和 mall-portal 各自继承并定制。不可独立运行。

## STRUCTURE

```
src/main/java/com/macro/mall/security/
├── annotation/     # @CacheException（标记缓存异常需抛出）
├── aspect/         # RedisCacheAspect（缓存 AOP 切面）
├── component/      # JWT 过滤器、AccessDenied/AuthenticationEntryPoint、动态权限
│   ├── JwtAuthenticationTokenFilter.java
│   ├── RestfulAccessDeniedHandler.java
│   ├── RestAuthenticationEntryPoint.java
│   ├── DynamicAccessDecisionManager.java
│   ├── DynamicSecurityFilter.java
│   ├── DynamicSecurityMetadataSource.java
│   └── DynamicSecurityService.java
├── config/         # SecurityConfig（基类）、IgnoreUrlsConfig、RedisConfig、SpringSecurityConfig
└── util/           # JwtTokenUtil、SpringUtil
```

## KEY EXTENSION POINTS

| 扩展点 | 方式 | 示例 |
|--------|------|------|
| 自定义安全配置 | 继承/覆盖 `SecurityConfig` | `mall-admin/config/MallSecurityConfig.java` |
| 动态权限数据源 | 实现 `DynamicSecurityService` | 从数据库加载资源-角色映射 |
| 白名单路径 | `application.yml` → `secure.ignored.urls` | 无需改代码 |
| 缓存异常处理 | 标注 `@CacheException` | 标记后缓存失败会抛异常而非静默 |

## ANTI-PATTERNS

- 不要在业务模块重写 JWT 逻辑 — 使用 `JwtTokenUtil`
- 不要硬编码白名单路径 — 通过 `IgnoreUrlsConfig` 从 YAML 读取
- 不要跳过 `DynamicSecurityFilter` 做权限判断 — 保持统一入口
