# mall-mbg — MyBatis Generator 模块

## OVERVIEW

MyBatis Generator 自动生成的数据访问层。包含 152 个 Entity、76 个 Mapper 接口、76 个 Mapper XML。**此模块代码由工具生成，禁止手动修改。**

## STRUCTURE

```
src/main/java/com/macro/mall/
├── mapper/     # 76 个 Mapper 接口（XxxMapper.java）
└── model/      # 152 个文件（Entity + Example 类）
src/main/resources/
├── generatorConfig.xml              # MBG 配置文件（表映射、生成规则）
└── com/macro/mall/mapper/           # 76 个 Mapper XML
```

## WORKFLOW

```bash
# 新增表的标准流程：
# 1. 在 generatorConfig.xml 中添加 <table> 配置
# 2. 运行 MBG 生成代码
# 3. 在业务模块（admin/portal）的 dao/ 包中编写扩展查询
```

## CONVENTIONS

- Entity 命名：与数据库表名 PascalCase 对应（`pms_product` → `PmsProduct`）
- 每个 Entity 伴随一个 `XxxExample` 类（用于条件查询）
- 主键使用 MySQL 自增: `identity="true"` + `MySql` statement
- 生成字段包含数据库 column remarks 作为 Java 注释
- 编码强制 UTF-8

## ANTI-PATTERNS

- **NEVER** 手动编辑此模块任何 Java/XML 文件 — 运行 MBG 会全部覆盖
- **NEVER** 在此模块写自定义 SQL — 放到业务模块的 `dao/` 包
- **NEVER** 在 Entity 上加业务逻辑方法 — Entity 纯 POJO
