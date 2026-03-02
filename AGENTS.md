# PROJECT KNOWLEDGE BASE

**Generated:** 2026-03-02
**Commit:** 8f5ceef
**Branch:** master (Spring Boot 2.7 + JDK 8; `dev-v3` branch = Spring Boot 3.2 + JDK 17)

## OVERVIEW

基于 [macrozheng/mall](https://github.com/macrozheng/mall) 的电商系统二次开发。多模块 Maven 项目，Spring Boot 2.7.5 + MyBatis + Elasticsearch + Redis + RabbitMQ + JWT。包含后台管理（mall-admin）、前台商城（mall-portal）、搜索服务（mall-search）三个可独立部署的应用。

## STRUCTURE

```
macroMall/
├── mall-common/     # 公共工具：CommonResult、异常处理、Swagger基类、日志配置
├── mall-mbg/        # MyBatis Generator 生成层：Entity + Mapper（勿手动修改）
├── mall-security/   # Spring Security 公共模块：JWT、动态权限、缓存切面
├── mall-admin/      # 后台管理 API（商品/订单/会员/促销/运营/权限）
├── mall-portal/     # 前台商城 API（首页/搜索/购物车/订单/会员）
├── mall-search/     # Elasticsearch 商品搜索服务
├── mall-demo/       # 框架测试沙盒（不参与生产部署）
└── document/        # 运维资料：SQL、Docker、Shell脚本、Postman、原型图
```

## WHERE TO LOOK

| 任务 | 位置 | 备注 |
|------|------|------|
| 新增数据库表 | `mall-mbg/src/main/resources/generatorConfig.xml` | 先配置再运行 MBG 生成 |
| 新增后台管理接口 | `mall-admin/src/main/java/com/macro/mall/controller/` | 按 Pms/Oms/Ums/Sms/Cms 前缀分类 |
| 新增前台接口 | `mall-portal/src/main/java/com/macro/mall/portal/controller/` | |
| 修改安全策略 | `mall-security/` + 各模块 `MallSecurityConfig.java` | Security 基类在 security 模块 |
| 修改统一返回格式 | `mall-common/.../common/api/CommonResult.java` | |
| 自定义复杂 SQL | 各模块 `dao/` 包 + `resources/dao/*.xml` | 不要修改 MBG 生成的 mapper |
| Docker 部署 | `document/docker/` + `document/sh/` | `run.sh` 为入口脚本 |
| 数据库初始化 | `document/sql/` | |
| API 调试集合 | `document/postman/` | |

## CONVENTIONS

### 分层架构（每个业务模块统一）

```
controller/     → REST 接口（@RestController）
service/        → 接口定义
service/impl/   → 业务实现（@Service）
dao/            → 自定义 Mapper（扩展 MBG 生成的 Mapper）
dto/            → 请求/响应 DTO（命名：XxxParam / XxxResult）
config/         → 模块级配置
component/      → 组件（定时任务、MQ监听器等）
```

### 命名规范

- **Controller**: `PmsProductController`（前缀区分业务域：Pms=商品, Oms=订单, Ums=用户, Sms=营销, Cms=内容）
- **Service**: 接口 `XxxService` → 实现 `XxxServiceImpl`
- **缓存Service**: 独立 `XxxCacheService`（Redis 操作与业务分离）
- **Mapper**: MBG 生成用 `XxxMapper`，自定义用 `XxxDao`
- **DTO**: 入参 `XxxParam`，出参 `XxxResult` 或直接用 Entity

### MyBatis Mapper 扫描路径

```yaml
mybatis:
  mapper-locations:
    - classpath:dao/*.xml           # 手写 SQL
    - classpath*:com/**/mapper/*.xml  # MBG 生成
```

### API 响应格式

统一使用 `CommonResult<T>` 包装，错误码定义在 `ResultCode` 枚举，可通过 `IErrorCode` 扩展。

### 依赖工具库

- **Hutool** (`cn.hutool:hutool-all`): 项目统一工具库，优先使用而非自造轮子
- **Lombok**: 所有 Model/DTO 必须使用
- **PageHelper**: MyBatis 分页

## ANTI-PATTERNS (THIS PROJECT)

- **NEVER** 手动修改 `mall-mbg` 生成的代码（Entity / Mapper / XML）— 运行 MBG 会覆盖
- **NEVER** 在业务 Service 中直接操作 Redis — 使用独立的 `XxxCacheService`
- **NEVER** 跳过 `CommonResult` 包装直接返回数据
- **NEVER** 硬编码安全白名单 — 使用 `application.yml` 中 `secure.ignored.urls`
- **NEVER** 在 Controller 中写业务逻辑 — Controller 只做参数校验和调用 Service

## TECH DEBT

- `OmsPortalOrderServiceImpl.java`: TODO — billing/delivery 字段待实现（2018年遗留）
- `HomeServiceImpl.java`: TODO — 暂时默认推荐所有商品（2019年遗留）
- `BaseSwaggerConfig.java`: `@SuppressWarnings("unchecked")` — Springfox 兼容问题
- `mall-admin/src/test/`: 测试目录结构缺少 `/java/` 层级（非标准 Maven 结构）

## CUSTOM ANNOTATIONS

| 注解 | 位置 | 用途 |
|------|------|------|
| `@FlagValidator` | mall-admin | 校验状态字段值在指定范围内（如 "0","1"） |
| `@CacheException` | mall-security | 标记方法应抛出缓存异常而非吞掉 |

## COMMANDS

```bash
# 构建全部模块（跳过测试，默认配置）
mvn clean package -DskipTests

# 构建 Docker 镜像（需要 Docker daemon）
mvn docker:build -DskipTests

# 仅启动 mall-admin（只需 MySQL + Redis）
cd mall-admin && mvn spring-boot:run

# 部署脚本
document/sh/run.sh           # 全量启动
document/sh/mall-admin.sh    # 单独启动 admin
document/sh/mall-portal.sh   # 单独启动 portal
document/sh/mall-search.sh   # 单独启动 search

# Docker Compose
document/docker/docker-compose-env.yml   # 基础设施（MySQL/Redis/ES/RabbitMQ）
document/docker/docker-compose-app.yml   # 应用服务
```

## NOTES

- Spring 默认 profile 为 `dev`，Docker 部署使用 `-Dspring.profiles.active=prod`
- 日志配置面向 ELK（LogStash TCP），分 4 个 appender：DEBUG/ERROR/BUSINESS/RECORD
- `WebLogAspect` 自动记录所有 Controller 请求响应（用于审计）
- JWT 密钥和过期时间在各模块 `application.yml` 中独立配置
- Swagger UI 地址: `/swagger-ui/`（已在安全白名单中）
- 文件上传支持 阿里云 OSS 和 MinIO 两种方式

## SWAGGER
这个项目的 Swagger 文档地址如下：
- 后台管理系统 (mall-admin)
-  http://localhost:8080/swagger-ui/
- 前台商城系统 (mall-portal)
-  http://localhost:8085/swagger-ui/
- 搜索服务 (mall-search)
-  http://localhost:8081/swagger-ui/