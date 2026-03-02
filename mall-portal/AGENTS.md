# mall-portal — 前台商城系统

## OVERVIEW

面向消费者的 REST API。包含首页推荐、商品展示、购物车、订单流程、会员中心、优惠券等功能。集成 RabbitMQ 处理延迟订单取消。

## STRUCTURE

```
src/main/java/com/macro/mall/portal/
├── controller/     # 13 个 Controller（Home、Cart、Order、Member 等）
├── service/        # 15 个 Service 接口
├── service/impl/   # 15 个 Service 实现
├── dao/            # 5 个自定义 Mapper
├── domain/         # 19 个领域对象（DTO/VO，本模块用 domain 而非 dto）
├── config/         # 9 个配置（Security、Swagger、RabbitMQ、Jackson 等）
├── component/      # 定时任务 + MQ 消费者
└── repository/     # 3 个 MongoDB Repository（浏览/阅读记录）
src/main/resources/
├── application.yml
└── dao/            # 5 个自定义 Mapper XML
```

## WHERE TO LOOK

| 任务 | 文件 |
|------|------|
| 订单流程 | `service/impl/OmsPortalOrderServiceImpl.java`（核心：`generateOrder`） |
| 购物车 | `service/impl/OmsCartItemServiceImpl.java` |
| 首页推荐 | `service/impl/HomeServiceImpl.java` |
| 订单超时取消 | `component/OrderTimeOutCancelTask.java`（定时扫描） |
| RabbitMQ 配置 | `config/RabbitMqConfig.java` |
| 会员认证 | `config/MallSecurityConfig.java` |

## CONVENTIONS

- DTO/VO 放 `domain/` 包（不同于 mall-admin 的 `dto/` 命名）
- MongoDB 用于非结构化数据存储（浏览记录等），通过 `repository/` 访问
- 事务注解 `@Transactional` 用在订单生成等关键操作
- RabbitMQ 延迟队列用于订单超时自动取消

## ANTI-PATTERNS

- 不要绕过 `generateOrder` 直接操作订单表 — 涉及库存、优惠券、积分联动
- `HomeServiceImpl` 中推荐逻辑为临时方案（TODO: 推荐所有商品）— 修改前注意
