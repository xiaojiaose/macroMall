# mall-admin — 后台管理系统

## OVERVIEW

后台管理 REST API。包含商品（Pms）、订单（Oms）、用户/权限（Ums）、营销（Sms）、内容（Cms）五大业务域，31 个 Controller。

## STRUCTURE

```
src/main/java/com/macro/mall/
├── controller/     # 31 个 REST Controller（按 Pms/Oms/Ums/Sms/Cms 前缀分域）
├── service/        # 31 个 Service 接口
├── service/impl/   # 31 个 Service 实现
├── dao/            # 22 个自定义 Mapper（复杂 SQL，扩展 MBG）
├── dto/            # 29 个 DTO（入参 XxxParam，出参 XxxResult）
├── config/         # 5 个配置类（Security、Swagger、OSS、MinIO、Jackson）
└── validator/      # 自定义校验注解（@FlagValidator）
src/main/resources/
├── application.yml      # 主配置
├── application-dev.yml  # 开发环境
├── application-prod.yml # 生产环境
└── dao/                 # 22 个自定义 Mapper XML
```

## WHERE TO LOOK

| 任务 | 文件 |
|------|------|
| 新增商品相关接口 | `controller/Pms*.java` + `service/Pms*.java` |
| 新增订单相关接口 | `controller/Oms*.java` |
| 修改 RBAC 权限 | `config/MallSecurityConfig.java` |
| 复杂查询 SQL | `dao/` + `resources/dao/` |
| Swagger 文档定制 | `config/SwaggerConfig.java` |
| 文件上传（OSS/MinIO）| `config/OssConfig.java` / `config/MinioConfig.java` |

## CONVENTIONS

- Controller 方法统一返回 `CommonResult<T>`
- 分页查询使用 `PageHelper.startPage()` + 返回 `CommonResult.success(CommonPage.restPage(list))`
- 自定义校验用 `@FlagValidator(value={"0","1"}, message="...")`
- 安全白名单在 `application.yml` → `secure.ignored.urls`
- JWT 配置: `tokenHeader=Authorization`, `tokenHead=Bearer `

## ANTI-PATTERNS

- 不要修改 `mall-mbg` 生成的 Mapper/Entity — 复杂查询放 `dao/` 包
- 不要在 Controller 中注入 Mapper — 通过 Service 层调用
