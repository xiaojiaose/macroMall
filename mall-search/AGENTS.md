# mall-search — 搜索服务

## OVERVIEW

基于 Elasticsearch 的商品搜索服务。独立部署的 Spring Boot 应用，提供商品导入、搜索、推荐等接口。

## STRUCTURE

```
src/main/java/com/macro/mall/search/
├── config/         # MyBatisConfig、SwaggerConfig
├── controller/     # EsProductController（搜索 API）
├── dao/            # EsProductDao（从 MySQL 读取数据用于 ES 导入）
├── domain/         # EsProduct、EsProductRelatedInfo（ES 文档模型）
├── repository/     # EsProductRepository（Spring Data Elasticsearch）
└── service/        # EsProductService + Impl
src/main/resources/
├── application.yml
└── application-dev.yml / application-prod.yml
```

## WHERE TO LOOK

| 任务 | 文件 |
|------|------|
| 修改搜索逻辑 | `service/impl/EsProductServiceImpl.java` |
| 修改 ES 文档结构 | `domain/EsProduct.java`（@Document 注解） |
| 修改 MySQL → ES 数据映射 | `dao/EsProductDao.java` + `resources/dao/EsProductDao.xml` |
| ES 连接配置 | `application-dev.yml` 中 `spring.elasticsearch` |

## CONVENTIONS

- ES Repository 使用 Spring Data Elasticsearch（继承 `ElasticsearchRepository`）
- 商品数据从 MySQL 批量导入 ES，非实时同步
- 搜索接口与 mall-admin/mall-portal 独立部署
