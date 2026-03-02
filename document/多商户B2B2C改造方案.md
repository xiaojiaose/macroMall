# 多商户（B2B2C）平台改造 — 完整细化方案

**项目**: macroMall（基于 macrozheng/mall 二次开发）
**日期**: 2026-03-02
**分支**: master (Spring Boot 2.7 + JDK 8)

---

## 一、现有系统全景盘点

### 1.1 现有数据表分类汇总

| 域 | 前缀 | 表数量 | 代表性表 |
|---|---|---|---|
| 商品 | `pms_` | 18 | product, sku_stock, brand, category, attribute, comment, feight_template, album |
| 订单 | `oms_` | 8 | order, order_item, cart_item, order_return_apply, order_return_reason, order_setting, order_operate_history, company_address |
| 用户 | `ums_` | 25 | member, admin, role, resource, menu, member_level, integration_consume_setting |
| 营销 | `sms_` | 13 | coupon, coupon_history, flash_promotion, flash_promotion_session, home_advertise, home_brand, home_new_product, home_recommend_product/subject |
| 内容 | `cms_` | 12 | subject, topic, help, prefrence_area, member_report, 及各 category/comment/relation |

### 1.2 多商户核心差距总结

| 子系统 | 现状 | 差距 |
|--------|------|------|
| **商户体系** | 不存在 | 无 shop/merchant 表、无入驻/审核/清退流程 |
| **商品归属** | `pms_product` 无 `shop_id` | 所有商品属于平台，无法区分商户 |
| **订单结构** | 扁平单订单 | 无法拆分多商户发货，1订单=1支付=1物流 |
| **购物车** | `oms_cart_item` 无商户维度 | 结算时无法按商户分组 |
| **运费** | `freightAmount` 硬编码为 0 | 无按商户运费模板计算逻辑 |
| **发货** | 平台统一发货 | `delivery_company/sn` 在 order 级别，无法按商户独立发货 |
| **退换货** | 平台统一处理 | `oms_order_return_apply` 无 `shop_id`，退货地址 `oms_company_address` 全局共享 |
| **退款** | 仅状态流转，无实际退款逻辑 | 无支付/退款 API 集成 |
| **优惠券** | 全场/指定分类/指定商品，无店铺券 | `sms_coupon` 无 `shop_id` |
| **秒杀** | 平台统一活动 | `sms_flash_promotion` 无商户维度 |
| **评价** | `pms_comment` 按 productId | 无 `shop_id`，商户无法管理自己的评价 |
| **首页推荐** | 全局推荐（广告/品牌/新品/热品/专题） | `sms_home_*` 全局，无商户店铺首页 |
| **CMS** | 全局文章/话题/帮助 | 无商户发布能力 |
| **权限** | `ums_admin` 全局权限，无数据隔离 | 商户能看到所有数据 |
| **结算** | 不存在 | 无佣金/分账/商户提现机制 |
| **会员体系** | 积分/成长值/等级 全平台统一 | 需决策：平台积分 vs 店铺积分 |
| **收藏/浏览** | MongoDB 中的 MemberProductCollection / MemberReadHistory | 无 `shop_id`，无「关注店铺」功能 |
| **消息通知** | 不存在 | 无站内信/消息中心 |

---

## 二、新增核心表设计

### 2.1 商户入驻申请表

```sql
CREATE TABLE `ums_merchant_apply` (
  `id`                  bigint(20)    NOT NULL AUTO_INCREMENT,
  -- 企业资质
  `company_name`        varchar(128)  NOT NULL COMMENT '企业/个体名称',
  `license_no`          varchar(64)   NOT NULL COMMENT '营业执照编号',
  `license_pic`         varchar(255)  NOT NULL COMMENT '营业执照照片URL',
  `legal_person`        varchar(32)   NOT NULL COMMENT '法人姓名',
  `legal_id_card`       varchar(32)   NOT NULL COMMENT '法人身份证号',
  `legal_id_card_front` varchar(255)  DEFAULT NULL COMMENT '身份证正面',
  `legal_id_card_back`  varchar(255)  DEFAULT NULL COMMENT '身份证反面',
  -- 经营信息
  `merchant_type`       int(1)        NOT NULL COMMENT '0-个人 1-企业 2-个体工商户',
  `main_category`       varchar(128)  DEFAULT NULL COMMENT '主营类目',
  `shop_name`           varchar(64)   NOT NULL COMMENT '期望店铺名',
  `shop_logo`           varchar(255)  DEFAULT NULL,
  -- 联系方式
  `contact_name`        varchar(32)   NOT NULL,
  `contact_phone`       varchar(20)   NOT NULL,
  `contact_email`       varchar(64)   DEFAULT NULL,
  -- 结算信息
  `bank_name`           varchar(64)   DEFAULT NULL COMMENT '开户行',
  `bank_account`        varchar(64)   DEFAULT NULL COMMENT '银行账号',
  `bank_holder`         varchar(32)   DEFAULT NULL COMMENT '开户人',
  -- 审核流程
  `status`              int(1)        DEFAULT 0 COMMENT '0-待审核 1-审核中 2-已通过 3-已驳回 4-已撤回',
  `audit_admin_id`      bigint(20)    DEFAULT NULL COMMENT '审核人',
  `audit_note`          varchar(512)  DEFAULT NULL COMMENT '审核备注/驳回原因',
  `audit_time`          datetime      DEFAULT NULL,
  `shop_id`             bigint(20)    DEFAULT NULL COMMENT '审核通过后关联的店铺ID',
  `create_time`         datetime      DEFAULT CURRENT_TIMESTAMP,
  `update_time`         datetime      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_license` (`license_no`),
  KEY `idx_status` (`status`),
  KEY `idx_phone` (`contact_phone`)
) COMMENT='商户入驻申请表';
```

### 2.2 店铺表

```sql
CREATE TABLE `ums_shop` (
  `id`                  bigint(20)    NOT NULL AUTO_INCREMENT,
  `apply_id`            bigint(20)    DEFAULT NULL COMMENT '关联申请单ID',
  `shop_name`           varchar(64)   NOT NULL,
  `logo`                varchar(255)  DEFAULT NULL,
  `banner`              varchar(255)  DEFAULT NULL COMMENT '店铺横幅',
  `description`         varchar(512)  DEFAULT NULL COMMENT '店铺简介',
  -- 企业信息（从申请表同步）
  `company_name`        varchar(128)  NOT NULL,
  `license_no`          varchar(64)   NOT NULL,
  `merchant_type`       int(1)        NOT NULL,
  `main_category`       varchar(128)  DEFAULT NULL,
  -- 运营状态
  `status`              int(1)        DEFAULT 1 COMMENT '0-待开业 1-营业中 2-冻结 3-已关闭',
  `freeze_reason`       varchar(256)  DEFAULT NULL,
  -- 平台配置
  `commission_rate`     decimal(5,2)  DEFAULT 5.00 COMMENT '佣金比例(%)',
  `settlement_cycle`    int(4)        DEFAULT 7 COMMENT '结算周期(天)',
  -- 结算账户
  `bank_name`           varchar(64)   DEFAULT NULL,
  `bank_account`        varchar(64)   DEFAULT NULL,
  `bank_holder`         varchar(32)   DEFAULT NULL,
  -- 统计（冗余，定时更新）
  `product_count`       int(11)       DEFAULT 0,
  `order_count`         int(11)       DEFAULT 0,
  `total_sales`         decimal(12,2) DEFAULT 0.00 COMMENT '累计销售额',
  `rating`              decimal(3,2)  DEFAULT 5.00,
  -- 时间
  `create_time`         datetime      DEFAULT CURRENT_TIMESTAMP,
  `update_time`         datetime      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`)
) COMMENT='店铺表';
```

### 2.3 商户操作日志表

```sql
CREATE TABLE `ums_shop_log` (
  `id`              bigint(20)    NOT NULL AUTO_INCREMENT,
  `shop_id`         bigint(20)    NOT NULL,
  `action`          varchar(32)   NOT NULL COMMENT 'AUDIT_PASS/AUDIT_REJECT/FREEZE/UNFREEZE/CLOSE/UPDATE_COMMISSION/...',
  `operator_id`     bigint(20)    NOT NULL COMMENT '平台管理员ID',
  `operator_name`   varchar(64)   DEFAULT NULL,
  `reason`          varchar(512)  DEFAULT NULL,
  `create_time`     datetime      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop` (`shop_id`)
) COMMENT='商户/店铺操作日志';
```

### 2.4 商户结算表

```sql
CREATE TABLE `oms_shop_settlement` (
  `id`                    bigint(20)    NOT NULL AUTO_INCREMENT,
  `settlement_sn`         varchar(32)   NOT NULL COMMENT '结算单号',
  `shop_id`               bigint(20)    NOT NULL,
  `start_time`            datetime      NOT NULL COMMENT '结算周期开始',
  `end_time`              datetime      NOT NULL COMMENT '结算周期结束',
  `order_count`           int(11)       DEFAULT 0 COMMENT '订单数',
  `order_amount`          decimal(10,2) NOT NULL COMMENT '订单总金额',
  `refund_amount`         decimal(10,2) DEFAULT 0.00 COMMENT '退款总金额',
  `freight_amount`        decimal(10,2) DEFAULT 0.00 COMMENT '运费总额',
  `platform_commission`   decimal(10,2) NOT NULL COMMENT '平台佣金',
  `settlement_amount`     decimal(10,2) NOT NULL COMMENT '商户应结金额',
  `status`                int(1)        DEFAULT 0 COMMENT '0-待确认 1-已确认 2-已打款 3-有争议',
  `confirm_time`          datetime      DEFAULT NULL,
  `payment_time`          datetime      DEFAULT NULL,
  `payment_proof`         varchar(255)  DEFAULT NULL COMMENT '打款凭证',
  `note`                  varchar(512)  DEFAULT NULL,
  `create_time`           datetime      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sn` (`settlement_sn`),
  KEY `idx_shop_status` (`shop_id`, `status`)
) COMMENT='商户结算账单';
```

### 2.5 结算明细表

```sql
CREATE TABLE `oms_shop_settlement_item` (
  `id`                  bigint(20)    NOT NULL AUTO_INCREMENT,
  `settlement_id`       bigint(20)    NOT NULL COMMENT '结算单ID',
  `order_id`            bigint(20)    NOT NULL COMMENT '子订单ID',
  `order_sn`            varchar(32)   DEFAULT NULL,
  `order_amount`        decimal(10,2) NOT NULL,
  `refund_amount`       decimal(10,2) DEFAULT 0.00,
  `commission_rate`     decimal(5,2)  NOT NULL COMMENT '结算时佣金比例(快照)',
  `commission_amount`   decimal(10,2) NOT NULL COMMENT '本单佣金',
  `settlement_amount`   decimal(10,2) NOT NULL COMMENT '本单应结',
  `order_status`        int(1)        NOT NULL COMMENT '订单状态快照',
  PRIMARY KEY (`id`),
  KEY `idx_settlement` (`settlement_id`)
) COMMENT='结算明细';
```

### 2.6 商户运费模板表

```sql
CREATE TABLE `pms_shop_freight_template` (
  `id`                bigint(20)    NOT NULL AUTO_INCREMENT,
  `shop_id`           bigint(20)    NOT NULL,
  `name`              varchar(64)   NOT NULL COMMENT '模板名称',
  `charge_type`       int(1)        DEFAULT 0 COMMENT '0-按重量 1-按件数 2-固定运费',
  `first_weight`      decimal(10,2) DEFAULT NULL COMMENT '首重(kg)/首件',
  `first_fee`         decimal(10,2) DEFAULT NULL COMMENT '首费(元)',
  `continue_weight`   decimal(10,2) DEFAULT NULL COMMENT '续重(kg)/续件',
  `continue_fee`      decimal(10,2) DEFAULT NULL COMMENT '续费(元)',
  `free_min_amount`   decimal(10,2) DEFAULT NULL COMMENT '满额包邮阈值',
  `dest`              varchar(512)  DEFAULT NULL COMMENT '配送区域(省市JSON)',
  `is_default`        int(1)        DEFAULT 0 COMMENT '是否默认模板',
  `status`            int(1)        DEFAULT 1 COMMENT '0-禁用 1-启用',
  `create_time`       datetime      DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_shop` (`shop_id`)
) COMMENT='商户运费模板';
```

### 2.7 站内消息表

```sql
CREATE TABLE `ums_message` (
  `id`          bigint(20)   NOT NULL AUTO_INCREMENT,
  `target_type` int(1)       NOT NULL COMMENT '0-平台管理员 1-商户管理员 2-会员',
  `target_id`   bigint(20)   NOT NULL COMMENT '接收人ID',
  `shop_id`     bigint(20)   DEFAULT NULL,
  `title`       varchar(128) NOT NULL,
  `content`     varchar(512) NOT NULL,
  `type`        varchar(32)  NOT NULL COMMENT 'ORDER/REFUND/SETTLEMENT/SYSTEM',
  `is_read`     int(1)       DEFAULT 0,
  `create_time` datetime     DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_target` (`target_type`, `target_id`, `is_read`)
) COMMENT='站内消息';
```

---

## 三、现有表改造清单（全量）

### 3.1 必须加 `shop_id` 的表

| 表名 | 加字段 | 说明 |
|------|--------|------|
| `pms_product` | `shop_id bigint(20) NOT NULL DEFAULT 0` | 核心：商品归属 |
| `pms_sku_stock` | 不加 | 通过 product_id 间接关联 |
| `oms_order` | `shop_id bigint(20) DEFAULT NULL` + `parent_id bigint(20) DEFAULT 0` | 子订单归属 + 父子关系 |
| `oms_order_item` | `shop_id bigint(20) DEFAULT NULL` | 订单明细归属 |
| `oms_cart_item` | `shop_id bigint(20) DEFAULT NULL` | 购物车按店铺分组 |
| `oms_order_return_apply` | `shop_id bigint(20) DEFAULT NULL` | 退货归属商户处理 |
| `oms_company_address` | `shop_id bigint(20) DEFAULT NULL` | 各商户独立退货地址 |
| `oms_order_operate_history` | `shop_id bigint(20) DEFAULT NULL` | 操作记录归属（可选） |
| `sms_coupon` | `shop_id bigint(20) DEFAULT NULL` | NULL=平台券，非NULL=店铺券 |
| `sms_coupon_history` | `shop_id bigint(20) DEFAULT NULL` | 领取记录归属 |
| `sms_flash_promotion` | `shop_id bigint(20) DEFAULT NULL` | NULL=平台活动，非NULL=店铺活动 |
| `sms_flash_promotion_product_relation` | 不加 | 通过 product → shop_id 间接关联 |
| `pms_comment` | `shop_id bigint(20) DEFAULT NULL` | 评价归属店铺 |
| `pms_comment_replay` | 不加 | 通过 comment → shop_id 间接关联 |
| `ums_admin` | `shop_id bigint(20) DEFAULT NULL` | NULL=平台管理员，非NULL=商户管理员 |
| `pms_brand` | 不加 | 品牌仍为全局概念（品牌≠商户） |
| `pms_product_category` | 不加 | 类目仍为平台统一管理 |

### 3.2 首页/CMS 相关（按需加 `shop_id`）

| 表名 | 策略 | 说明 |
|------|------|------|
| `sms_home_advertise` | ⚠️ 暂不加 | 首页广告保持平台级管控（商户付费投放另做） |
| `sms_home_brand` | ⚠️ 暂不加 | 品牌推荐保持平台级 |
| `sms_home_new_product` | ⚠️ 暂不加 | 可基于 product → shop_id 间接筛选 |
| `sms_home_recommend_product` | ⚠️ 暂不加 | 同上 |
| `sms_home_recommend_subject` | ⚠️ 暂不加 | 专题保持平台级 |
| `cms_subject` | 可选加 | 如果允许商户发文章则加，否则保持平台级 |

### 3.3 不需要改动的表

| 表名 | 原因 |
|------|------|
| `pms_product_attribute` / `_category` / `_value` | 属性体系全局共享 |
| `pms_product_ladder` / `pms_product_full_reduction` | 通过 product → shop_id 间接关联 |
| `pms_member_price` | 通过 product → shop_id 间接关联 |
| `pms_album` / `pms_album_pic` | 画册功能，无需隔离 |
| `ums_member` / `ums_member_level` | 会员体系保持平台统一 |
| `ums_role` / `ums_resource` / `ums_menu` | 角色/资源/菜单 全局定义，通过角色分配控制 |
| `ums_integration_consume_setting` | 积分规则全局 |
| `oms_order_setting` | 订单超时配置全局（可扩展为按商户） |
| `oms_order_return_reason` | 退货原因字典全局共享 |
| `cms_help` / `cms_help_category` | 帮助中心全局 |
| `cms_topic` / `cms_topic_category` | 话题全局 |

---

## 四、全子系统改造详述

### 4.1 商户管理子系统（新建）

**生命周期**: 注册申请 → 平台审核 → 开店 → 运营 → (冻结/解冻) → 关闭清退

**平台端接口** (`UmsMerchantController`):

| 接口 | 方法 | 说明 |
|------|------|------|
| `/merchant/apply/list` | POST | 入驻申请列表（支持按状态筛选） |
| `/merchant/apply/{id}` | GET | 申请详情 |
| `/merchant/apply/audit` | POST | 审核（通过自动建店+建账号/驳回填理由） |
| `/merchant/shop/list` | GET | 所有店铺列表 |
| `/merchant/shop/{id}` | GET | 店铺详情 |
| `/merchant/shop/freeze` | POST | 冻结店铺（商品自动下架） |
| `/merchant/shop/unfreeze` | POST | 解冻店铺 |
| `/merchant/shop/close` | POST | 关闭清退（需先完成所有未完订单） |
| `/merchant/shop/updateCommission` | POST | 修改佣金比例 |
| `/merchant/shop/{id}/logs` | GET | 操作日志 |

**商户端接口** (`UmsShopController`):

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/apply` | POST | 提交入驻申请（开放接口，无需登录） |
| `/shop/apply/status` | GET | 查询申请进度（手机号+验证码） |
| `/shop/apply/withdraw` | POST | 撤回申请 |
| `/shop/info` | GET | 当前店铺信息 |
| `/shop/info/update` | POST | 修改店铺基本信息 |
| `/shop/settlement/update` | POST | 修改结算账户 |
| `/shop/dashboard` | GET | 店铺概况面板 |

**审核通过自动化**:

1. 创建 `ums_shop` 记录
2. 创建 `ums_admin` 记录（`shop_id` = 新店铺ID）
3. 分配 `ROLE_MERCHANT_ADMIN` 角色
4. 更新申请单状态
5. 记录操作日志
6. 发送通知（短信/邮件，含初始密码）

**审核通过核心代码逻辑**:

```java
@Service
public class UmsMerchantServiceImpl implements UmsMerchantService {

    @Transactional
    public void auditPass(Long applyId, Long auditAdminId, String auditNote) {
        UmsMerchantApply apply = applyMapper.selectByPrimaryKey(applyId);
        Asserts.failIf(apply.getStatus() != 0 && apply.getStatus() != 1, "该申请不可审核");

        // 1. 创建店铺
        UmsShop shop = new UmsShop();
        shop.setApplyId(applyId);
        shop.setShopName(apply.getShopName());
        shop.setCompanyName(apply.getCompanyName());
        shop.setLicenseNo(apply.getLicenseNo());
        shop.setMerchantType(apply.getMerchantType());
        shop.setMainCategory(apply.getMainCategory());
        shop.setBankName(apply.getBankName());
        shop.setBankAccount(apply.getBankAccount());
        shop.setBankHolder(apply.getBankHolder());
        shop.setStatus(1); // 营业中
        shopMapper.insert(shop);

        // 2. 创建商户管理员账号
        UmsAdmin merchantAdmin = new UmsAdmin();
        merchantAdmin.setUsername(apply.getContactPhone());
        merchantAdmin.setPassword(passwordEncoder.encode("初始密码"));
        merchantAdmin.setShopId(shop.getId());
        merchantAdmin.setNickName(apply.getShopName() + "-管理员");
        merchantAdmin.setEmail(apply.getContactEmail());
        merchantAdmin.setStatus(1);
        adminMapper.insert(merchantAdmin);

        // 3. 分配商户管理员角色
        UmsAdminRoleRelation roleRelation = new UmsAdminRoleRelation();
        roleRelation.setAdminId(merchantAdmin.getId());
        roleRelation.setRoleId(MERCHANT_ADMIN_ROLE_ID);
        adminRoleRelationMapper.insert(roleRelation);

        // 4. 更新申请单状态
        apply.setStatus(2);
        apply.setAuditAdminId(auditAdminId);
        apply.setAuditNote(auditNote);
        apply.setAuditTime(new Date());
        apply.setShopId(shop.getId());
        applyMapper.updateByPrimaryKeySelective(apply);

        // 5. 记录日志
        logAction(shop.getId(), "AUDIT_PASS", auditAdminId, auditNote);

        // 6. 发送通知
        notifyMerchant(apply, merchantAdmin);
    }
}
```

**冻结联动**:

- 店铺状态 → 2(冻结)
- 该店铺所有商品 `publish_status` → 0(下架)
- 该店铺管理员 `status` → 0(禁用)
- 前台搜索结果排除该店铺商品

---

### 4.2 权限与数据隔离子系统

**角色预置**:

| 角色 | shop_id | 数据范围 | 可见菜单 |
|------|---------|---------|---------|
| `ROLE_SUPER_ADMIN` | NULL | 全部 | 全部 |
| `ROLE_PLATFORM_OPS` | NULL | 全部 | 商户管理 + 全局订单/商品/营销 |
| `ROLE_MERCHANT_ADMIN` | 具体值 | 仅本店 | 本店商品/订单/售后/优惠券/结算/店铺设置 |
| `ROLE_MERCHANT_OPS` | 具体值 | 仅本店 | 本店商品/订单/售后（不含结算/店铺设置） |

**数据隔离方案 — MyBatis 拦截器**:

```java
@Component
public class ShopDataScopeInterceptor implements Interceptor {
    // 需要数据隔离的表列表
    private static final Set<String> SCOPED_TABLES = Set.of(
        "pms_product", "oms_order", "oms_order_item", "oms_cart_item",
        "oms_order_return_apply", "oms_company_address",
        "sms_coupon", "sms_coupon_history", "pms_comment",
        "sms_flash_promotion"
    );

    @Override
    public Object intercept(Invocation invocation) {
        Long shopId = ShopContextHolder.getShopId();
        if (shopId == null) return invocation.proceed(); // 平台管理员不限
        // 自动改写 SQL: SELECT/UPDATE/DELETE 追加 AND shop_id = #{shopId}
    }
}
```

**JWT Token 改造**:

- 现有 payload: `{sub: username, exp: ...}`
- 改造后: `{sub: username, shopId: 123, exp: ...}` (平台管理员 shopId 为 null)
- `JwtAuthenticationTokenFilter` 解析后写入 `ShopContextHolder`

**ThreadLocal 上下文**:

```java
public class ShopContextHolder {
    private static final ThreadLocal<Long> SHOP_ID = new ThreadLocal<>();

    public static void setShopId(Long shopId) { SHOP_ID.set(shopId); }
    public static Long getShopId() { return SHOP_ID.get(); }
    public static void clear() { SHOP_ID.remove(); }

    // 在 JwtAuthenticationTokenFilter 中解析 token 后设置
}
```

**菜单隔离**:

- `ums_menu` 新增 `scope` 字段: `0=全部可见, 1=仅平台, 2=仅商户`
- 登录后根据 admin 的 shop_id 过滤可见菜单

---

### 4.3 商品子系统改造

**数据库**: `pms_product` 加 `shop_id`

**商品审核流程**（新增，原系统有 `verify_status` 字段但未完整实现）:

```
商户创建商品(verify_status=0 待审核)
  → 平台审核通过(verify_status=1) → 商户可上架(publish_status=1)
  → 平台驳回(verify_status=2) → 商户修改后重新提交
```

**改动清单**:

| 文件 | 改动 |
|------|------|
| `PmsProductServiceImpl` | create/update 自动注入 shopId |
| `PmsProductController` (admin) | 平台端：审核接口；商户端：CRUD 自动隔离 |
| `PmsSkuStockController` | 通过 productId → shopId 校验归属 |
| `PmsBrandController` | 品牌保持全局（商户可选用，不可自建品牌 — 或放开自建需审核） |
| `PmsProductCategoryController` | 类目保持平台统一管理 |
| `EsProduct` (mall-search) | 增加 `shopId`、`shopName` 字段 |
| `EsProductDao.xml` | 同步查询增加 shop 信息 |

**决策点**: 品牌是否允许商户自建？

- **方案A**: 品牌全局管理，商户从已有品牌中选择 → 简单
- **方案B**: 商户可自建品牌（需平台审核）→ `pms_brand` 加 `shop_id` + `verify_status`

---

### 4.4 订单子系统改造（最复杂）

#### 4.4.1 订单拆分

**现有流程**: 购物车 → 1 个 OmsOrder → N 个 OmsOrderItem → 1 次支付

**改造后流程**:

```
购物车
  ├── 按 shop_id 分组 CartItem
  │
  ├── 创建 1 个主订单 (parent_id=0, shop_id=NULL)
  │   └── 用于统一支付，payAmount = 所有子订单 payAmount 之和
  │
  ├── 创建 N 个子订单 (parent_id=主订单ID, shop_id=商户ID)
  │   ├── 子订单1: 商户A 的商品 → 独立运费、独立优惠券
  │   ├── 子订单2: 商户B 的商品 → 独立运费、独立优惠券
  │   └── 每个子订单有独立的 OmsOrderItem
  │
  ├── 1 次支付（支付主订单总额）
  │   └── 支付成功 → 所有子订单状态批量更新为「待发货」
  │
  └── 各商户独立操作自己的子订单
      ├── 独立发货（delivery_company/delivery_sn 在子订单上）
      ├── 独立售后
      └── 独立状态流转
```

#### 4.4.2 订单号生成改造

```
主订单号: 20260302 01 01 000001 (现有格式)
子订单号: 20260302 01 01 000001 - 01 (父订单号 + 商户序号)
```

#### 4.4.3 受影响的核心方法

| 方法 | 文件 | 改动 |
|------|------|------|
| `generateConfirmOrder` | OmsPortalOrderServiceImpl:72 | 购物车商品按 shop_id 分组展示，运费按店铺分别计算 |
| `generateOrder` | OmsPortalOrderServiceImpl:96 | **重构核心**: 拆分为主订单+N个子订单 |
| `calcCartAmount` | OmsPortalOrderServiceImpl:779 | 运费按商户分别计算后累加 |
| `calcPayAmount` | OmsPortalOrderServiceImpl:564 | 子订单独立计算，主订单汇总 |
| `handleCouponAmount` | OmsPortalOrderServiceImpl:653 | 平台券跨店均摊 vs 店铺券仅限本店 |
| `lockStock` | OmsPortalOrderServiceImpl:750 | 逻辑不变，但需校验商品归属 |
| `paySuccess` | OmsPortalOrderServiceImpl:255 | 改为更新所有子订单状态 |
| `cancelOrder` | OmsPortalOrderServiceImpl:315 | 取消主订单 → 级联取消所有子订单 |
| `cancelTimeOutOrder` | OmsPortalOrderServiceImpl:286 | 超时取消主订单 → 级联子订单 |
| `confirmReceiveOrder` | OmsPortalOrderServiceImpl:360 | 改为确认单个子订单，全部确认后主订单完成 |
| `list` / `detail` | OmsPortalOrderServiceImpl:376/419 | 列表展示主订单，详情展示子订单分组 |

#### 4.4.4 订单生成伪代码

```java
public Map<String, Object> generateOrder(OrderParam orderParam) {
    // 1. 获取购物车商品（已有逻辑）
    List<CartPromotionItem> cartItems = ...;

    // 2. 【新增】按 shop_id 分组
    Map<Long, List<CartPromotionItem>> shopItemsMap = cartItems.stream()
        .collect(Collectors.groupingBy(CartPromotionItem::getShopId));

    // 3. 创建主订单（金额为所有子订单之和）
    OmsOrder mainOrder = buildMainOrder(...);  // parent_id=0, shop_id=null
    orderMapper.insert(mainOrder);

    // 4. 按商户创建子订单
    for (Map.Entry<Long, List<CartPromotionItem>> entry : shopItemsMap.entrySet()) {
        Long shopId = entry.getKey();
        List<CartPromotionItem> shopItems = entry.getValue();

        OmsOrder subOrder = buildSubOrder(mainOrder, shopId, shopItems);
        subOrder.setFreightAmount(calcShopFreight(shopId, shopItems));
        subOrder.setParentId(mainOrder.getId());
        subOrder.setShopId(shopId);
        orderMapper.insert(subOrder);

        // 子订单的 OrderItem
        for (CartPromotionItem item : shopItems) {
            OmsOrderItem orderItem = buildOrderItem(item, subOrder);
            orderItem.setShopId(shopId);
        }
    }

    // 5. 支付仍然针对主订单
    return result;
}
```

#### 4.4.5 发货改造

| 改动 | 详情 |
|------|------|
| **发货主体** | 商户只能对自己的子订单发货 |
| **批量发货** | `OmsOrderController.delivery` 需校验 shopId 归属 |
| **物流信息** | `delivery_company/delivery_sn/delivery_time` 在子订单级别 |
| **自动收货** | 各子订单独立计时 auto_confirm_day |
| **主订单状态** | 当所有子订单都发货 → 主订单 status=2；部分发货 → 主订单新增状态「部分发货」 |

#### 4.4.6 订单状态扩展

```
现有: 0-待付款 1-待发货 2-已发货 3-已完成 4-已关闭 5-无效
新增: 6-部分发货(仅主订单) 7-部分完成(仅主订单)

主订单状态由子订单状态聚合决定：
- 所有子订单=1 → 主订单=1
- 任一子订单=2, 其余仍=1 → 主订单=6(部分发货)
- 所有子订单=2 → 主订单=2
- 任一子订单=3, 其余未完 → 主订单=7(部分完成)
- 所有子订单=3 → 主订单=3
```

---

### 4.5 运费子系统（新建）

**现状**: `PmsFeightTemplate` 表已存在但未被使用（`freightAmount` 硬编码为 0）

**改造**:

- 新建 `pms_shop_freight_template`（按商户独立运费模板）
- 或复用 `pms_feight_template` 加 `shop_id`
- 计算逻辑:

```
每个子订单的运费 =
  该商户的运费模板.compute(该店商品重量/件数/目的地)
  如果满额包邮则 = 0
主订单运费 = 所有子订单运费之和
```

---

### 4.6 退换货子系统改造

**现状**: `OmsOrderReturnApply` 流程: 用户申请(status=0) → 平台确认(1) → 完成(2) / 拒绝(3)。仅状态流转，无实际退款。

**改造后**:

| 改动 | 详情 |
|------|------|
| `oms_order_return_apply` 加 `shop_id` | 退货申请归属到商户 |
| 退货审核主体变更 | 由商户处理自己店铺的退货（平台可介入仲裁） |
| `oms_company_address` 加 `shop_id` | 各商户配置自己的退货地址 |
| 退货关联子订单 | `order_id` 指向子订单ID而非主订单 |
| 退款影响结算 | 退款成功 → 该笔订单从结算周期中扣减 |

**退换货状态扩展**:

```
现有: 0-待处理 1-退货中 2-已完成 3-已拒绝
新增: 4-平台介入(商户与买家争议时)
```

---

### 4.7 优惠券子系统改造

**现状**: 3 种 useType (0-全场, 1-指定分类, 2-指定商品)，均为平台级。

**改造后**:

| 券类型 | shop_id | 范围 | 发行者 |
|--------|---------|------|--------|
| 平台全场券 | NULL | 所有商品 | 平台 |
| 平台分类券 | NULL | 指定分类 | 平台 |
| 平台指定商品券 | NULL | 指定商品 | 平台 |
| **店铺全场券** | 具体值 | 该店所有商品 | 商户 |
| **店铺分类券** | 具体值 | 该店指定分类商品 | 商户 |
| **店铺指定商品券** | 具体值 | 该店指定商品 | 商户 |

**下单时优惠券处理**:

- 一个主订单可使用 **1 张平台券** + **每个子订单各 1 张店铺券**
- 平台券金额按比例分摊到各子订单的 `couponAmount`
- 店铺券仅计算该店铺子订单的金额
- `OrderParam` 改造: `couponId` → `platformCouponId` + `Map<Long, Long> shopCouponMap` (shopId → couponId)

**优惠券处理改造伪代码**:

```java
if (coupon.getShopId() != null) {
    // 店铺券：只对该店铺的 OrderItem 生效
    List<OmsOrderItem> shopItems = orderItemList.stream()
        .filter(item -> coupon.getShopId().equals(item.getShopId()))
        .collect(Collectors.toList());
    calcPerCouponAmount(shopItems, coupon);
}
```

---

### 4.8 秒杀子系统改造

**现状**: `SmsFlashPromotion` → `SmsFlashPromotionSession` → `SmsFlashPromotionProductRelation`

**改造**: `sms_flash_promotion` 加 `shop_id`

- **平台秒杀**: shop_id=NULL，平台运营挑选商品
- **店铺秒杀**: shop_id=具体值，商户自行设置
- 前台秒杀页面可按全部/店铺筛选

---

### 4.9 评价子系统改造

**现状**: `pms_comment` 按 product_id 关联，`pms_comment_replay` 支持回复

**改造**:

- `pms_comment` 加 `shop_id`（从商品继承）
- 商户可查看/管理/回复自己店铺的评价
- 评价影响店铺评分: `ums_shop.rating` 定时统计更新
- `pms_comment_replay` 回复人可区分「商户回复」vs「平台回复」

---

### 4.10 首页与店铺门面

**平台首页**: 保持现有结构不变（`sms_home_*` 全局管控）

**店铺首页**（新增）:

- 前台新增 `/shop/{shopId}` 路由
- 展示: 店铺信息 + 店铺内商品列表 + 店铺评分
- 可选: 店铺内分类导航、店铺公告

**CMS决策**:

- 一期: CMS 内容保持平台级
- 二期可选: 商户可发布店铺动态/公告

---

### 4.11 会员与积分

**决策: 积分/成长值保持平台统一**

| 项目 | 策略 | 理由 |
|------|------|------|
| 积分 | 平台统一 | 积分可跨店使用，用户体验更好 |
| 成长值 | 平台统一 | 会员等级全平台通用 |
| 会员等级 | 平台统一 | 不同店铺同一等级享受相同权益 |

**新增**: 「关注店铺」功能

```java
// MongoDB Collection
@Document(collection = "memberShopAttention")
public class MemberShopAttention {
    private Long memberId;
    private Long shopId;
    private String shopName;
    private String shopLogo;
    private Date createTime;
}
```

---

### 4.12 结算子系统（新建）

**结算周期**: 按商户 `settlement_cycle` (默认T+7) 自动生成

**结算流程**:

```
子订单「确认收货」且过退货期
  → 定时任务扫描可结算订单
  → 按 shop_id 聚合生成 oms_shop_settlement
  → 商户确认结算单
  → 平台财务审核打款
  → 标记已打款 + 上传凭证
```

**结算公式**:

```
应结金额 = 订单实付金额 - 运费(归商户) - 退款金额 - 平台佣金
平台佣金 = (订单实付金额 - 运费) × 佣金比例%
```

**平台端接口** (`OmsSettlementController`):

| 接口 | 说明 |
|------|------|
| `/settlement/list` | 结算单列表（支持按商户/状态/时间筛选） |
| `/settlement/{id}` | 结算单详情 + 明细 |
| `/settlement/confirm` | 平台确认结算 |
| `/settlement/pay` | 标记已打款 |

**商户端接口**:

| 接口 | 说明 |
|------|------|
| `/shop/settlement/list` | 本店结算单列表 |
| `/shop/settlement/{id}` | 结算单详情 |
| `/shop/settlement/confirm` | 商户确认（或提出争议） |
| `/shop/settlement/stats` | 待结算/已结算/累计金额统计 |

---

### 4.13 消息通知（新建）

**现状**: 项目无消息系统

**新增**: 基于 RabbitMQ 的事件通知（已有 MQ 基础设施）

| 事件 | 通知对象 | 方式 |
|------|---------|------|
| 入驻审核通过/驳回 | 商户联系人 | 短信 |
| 新订单产生 | 商户 | 站内信 + 可选短信 |
| 退货申请 | 商户 | 站内信 |
| 发货提醒 | 买家 | 站内信 |
| 结算单生成 | 商户 | 站内信 |
| 店铺冻结/解冻 | 商户 | 短信 + 站内信 |

---

## 五、Elasticsearch 改造 (mall-search)

| 改动 | 详情 |
|------|------|
| `EsProduct` 新增字段 | `shopId`, `shopName`, `shopLogo`, `shopRating` |
| `EsProductDao.xml` | JOIN `ums_shop` 获取店铺信息 |
| 搜索支持 | 按 `shopId` 筛选、按店铺聚合 |
| 店铺搜索 | 新增 `EsShopController` 支持搜索店铺 |

---

## 六、分阶段实施计划

```
Phase 1 — 商户管理基础（3 周）
├── 1a. 数据库建表 (3天)
│   ├── 新建: ums_merchant_apply, ums_shop, ums_shop_log
│   ├── 改表: ums_admin 加 shop_id
│   ├── 预置角色数据: ROLE_MERCHANT_ADMIN/OPS
│   ├── 菜单数据: 增加 scope 字段 + 商户可见菜单
│   └── 重跑 MBG
│
├── 1b. 安全改造 (4天)
│   ├── JWT 携带 shopId
│   ├── ShopContextHolder (ThreadLocal)
│   ├── MyBatis 数据隔离拦截器
│   ├── 菜单按 scope 过滤
│   └── SecurityConfig 区分平台/商户接口白名单
│
├── 1c. 商户入驻流程 (3天)
│   ├── UmsMerchantController (平台审核)
│   ├── UmsShopController (商户申请)
│   ├── 审核通过自动化 (建店+建账号+分角色)
│   └── 通知
│
├── 1d. 商户运营管理 (2天)
│   ├── 冻结/解冻/关闭清退
│   ├── 操作日志
│   └── 佣金配置
│
└── ✅ 验收: 商户可申请、平台可审核，商户登录后只看到自有空数据

Phase 2 — 商品多商户化（2 周）
├── pms_product 加 shop_id + 数据迁移(现有商品→shop_id=0自营)
├── 商品管理按 shop_id 隔离
├── 商品审核流程 (verify_status)
├── ES 文档增加 shopId 相关字段
├── 前台商品详情页展示店铺信息
└── ✅ 验收: 商户可上架商品，前台可看到店铺信息

Phase 3 — 订单拆分 + 运费（4 周）⚠️ 最复杂
├── 3a. 数据库改表 (2天)
│   ├── oms_order 加 parent_id/shop_id
│   ├── oms_order_item/oms_cart_item 加 shop_id
│   ├── 新建 pms_shop_freight_template
│   └── 数据迁移(现有订单 parent_id=0)
│
├── 3b. 购物车改造 (3天)
│   ├── 加入购物车时记录 shop_id
│   ├── 确认订单页按店铺分组展示
│   └── 运费按商户独立计算
│
├── 3c. 订单生成重构 (5天)
│   ├── generateOrder → 主订单 + N子订单
│   ├── 订单号生成改造
│   ├── 优惠券分摊逻辑(平台券+店铺券)
│   ├── 库存锁定(逻辑不变)
│   └── MQ延迟取消(针对主订单)
│
├── 3d. 订单状态管理 (3天)
│   ├── 子订单独立状态流转
│   ├── 主订单状态聚合
│   ├── 部分发货/部分完成
│   ├── 确认收货(单个子订单)
│   └── 取消订单(级联子订单)
│
├── 3e. 商户发货 (2天)
│   ├── 商户端发货接口(限本店子订单)
│   └── 物流信息赋值到子订单
│
└── ✅ 验收: 混合购物车可正确拆单、各商户独立发货、状态独立流转

Phase 4 — 售后 + 评价（2 周）
├── oms_order_return_apply 加 shop_id
├── oms_company_address 加 shop_id
├── 退货审核权移交商户
├── 平台仲裁介入机制
├── pms_comment 加 shop_id
├── 商户可管理/回复自己的评价
├── 店铺评分定时计算
└── ✅ 验收: 买家可按子订单申请退货、商户处理、评价归属店铺

Phase 5 — 营销多商户化（2 周）
├── sms_coupon 加 shop_id → 店铺券
├── 下单优惠券逻辑改造(平台券+店铺券并用)
├── sms_flash_promotion 加 shop_id → 店铺秒杀
├── 商户端优惠券/秒杀管理界面
└── ✅ 验收: 商户可发自己的券和秒杀活动

Phase 6 — 结算系统（2-3 周）
├── oms_shop_settlement + settlement_item 表
├── 定时结算任务
├── 平台端结算管理
├── 商户端结算查看/确认
├── 退款扣减逻辑
└── ✅ 验收: 确认收货超过退货期的订单自动进入结算，商户可查看账单

Phase 7 — 店铺门面 + 搜索 + 收藏（1-2 周）
├── 前台店铺首页 /shop/{shopId}
├── 店铺内搜索
├── 关注店铺功能 (MongoDB)
├── 店铺搜索 (ES)
└── ✅ 验收: 用户可浏览/关注/搜索店铺

Phase 8 — 消息通知 + 收尾（1 周）
├── 站内信表/接口
├── 关键事件通知(订单/退货/结算/冻结)
├── 全流程集成测试
└── ✅ 验收: 全链路闭环
```

**总工时估算**: 16-20 周（含测试），建议按 Phase 分批交付上线。

---

## 七、关键技术决策汇总

| # | 决策点 | 建议方案 | 备选 | 理由 |
|---|--------|---------|------|------|
| 1 | 商户后台 | 复用 mall-admin + 数据隔离 | 新建 mall-merchant 模块 | 改动小，复用权限/Swagger/日志 |
| 2 | 订单拆分时机 | 下单时拆分 | 支付后拆分 | 用户需在支付前看到按店铺的运费明细 |
| 3 | 数据隔离 | MyBatis 拦截器 | 每次手动 where | 不侵入业务代码 |
| 4 | 运费计算 | 商户独立运费模板 | 全局统一运费 | 各商户发货地/运费策略不同 |
| 5 | 支付分账 | 一期平台统一收款+定期结算 | 微信/支付宝分账API | 分账 API 接入门槛高，二期做 |
| 6 | 积分体系 | 保持平台统一 | 按店铺独立积分 | 跨店使用体验好 |
| 7 | 品牌管理 | 一期保持全局 | 商户可自建品牌 | 降低复杂度 |
| 8 | 类目管理 | 平台统一 | 商户自定义类目 | 保持前台类目一致性 |
| 9 | CMS内容 | 一期平台级 | 商户可发布 | 降低复杂度 |
| 10 | 首页推荐 | 保持平台管控 | 算法推荐 | 维持平台运营控制力 |
| 11 | 退款实现 | 一期仍手动退款 | 对接支付宝/微信退款API | 与支付改造一同做 |

---

## 八、风险清单

| # | 风险 | 影响 | 缓解措施 |
|---|------|------|---------|
| 1 | `OmsPortalOrderServiceImpl` 794行重构 | 订单流程核心，改错影响全局 | 先写单元测试覆盖现有逻辑，再重构 |
| 2 | MBG 覆盖所有 Entity | 加字段需重跑，影响全部 mapper | 自定义 dao/ 中 SQL 同步更新 |
| 3 | 数据迁移 | 现有商品/订单需设默认 shop_id | 编写迁移脚本，设 shop_id=0 为「平台自营」 |
| 4 | 性能 | 数据隔离拦截器每次查询追加条件 | shop_id 加索引；拦截器只对 SCOPED_TABLES 生效 |
| 5 | 前端配套 | mall-admin-web / mall-app-web 都需改 | 与前端团队并行开发 |
| 6 | TODO 遗留 | billing/delivery 字段(2018)、推荐逻辑(2019) | Phase 3 订单重构时顺带清理 |
| 7 | `oms_order_setting` 全局配置 | 全局超时时间不一定适用所有商户 | 一期保持全局，二期可按商户配置 |
| 8 | MongoDB 集合无 shop_id | MemberProductCollection / MemberReadHistory | 加 shopId 字段 + 索引 |

---

## 九、商户管理后台（完整设计）

### 9.1 架构决策：复用 mall-admin 而非新建模块

| 维度 | 复用 mall-admin（推荐） | 新建 mall-merchant 模块 |
|------|----------------------|----------------------|
| 代码量 | 改造现有 Controller + 数据隔离 | 完全重写一套 CRUD |
| 安全框架 | 复用 mall-security + JWT | 重复集成一套 |
| Swagger/日志 | 复用 | 重新配置 |
| 部署 | 单一 admin 进程，菜单区分 | 多一个独立部署单元 |
| 前端 | mall-admin-web 增加商户视角路由 | 需要全新前端项目 |
| **结论** | **一期推荐** | 二期如果商户体量大再拆 |

**核心思路**: 登录后根据 `ums_admin.shop_id` 判断身份 → `shop_id = NULL` 走平台视角，`shop_id != NULL` 走商户视角 → 同一套 Controller 通过数据隔离拦截器自动过滤数据 → 前端菜单按 `scope` 字段控制可见性。

---

### 9.2 商户后台完整功能清单

#### 📊 工作台（Dashboard）

| 功能 | 接口 | 说明 |
|------|------|------|
| 店铺概况面板 | `GET /shop/dashboard` | 今日/本周/本月核心指标 |
| 待处理事项 | `GET /shop/dashboard/todo` | 未处理订单/退货/审核中商品数 |

**Dashboard 数据项**:

```
┌─────────────────────────────────────────────────────────┐
│ 店铺工作台                                              │
├──────────────┬──────────────┬──────────────┬────────────┤
│ 今日订单数    │ 今日销售额    │ 待发货订单    │ 退货待处理  │
│     12       │  ¥3,580.00   │     5        │     2      │
├──────────────┴──────────────┴──────────────┴────────────┤
│ 商品统计                                                │
│ 在售: 128  │  已下架: 15  │  审核中: 3  │  被驳回: 1  │
├─────────────────────────────────────────────────────────┤
│ 经营数据（近7天趋势图）                                   │
│ - 订单量趋势                                            │
│ - 销售额趋势                                            │
│ - 退款金额趋势                                           │
├─────────────────────────────────────────────────────────┤
│ 结算概况                                                │
│ 待结算: ¥12,350.00  │  本月已结: ¥45,800.00            │
└─────────────────────────────────────────────────────────┘
```

**Dashboard 接口返回结构**:

```java
@Data
public class ShopDashboardResult {
    // 今日数据
    private Integer todayOrderCount;
    private BigDecimal todaySalesAmount;
    private Integer todayVisitorCount;

    // 待处理
    private Integer pendingDeliveryCount;    // 待发货
    private Integer pendingReturnCount;      // 待处理退货
    private Integer pendingAuditCount;       // 审核中商品
    private Integer rejectedProductCount;    // 被驳回商品

    // 商品统计
    private Integer onSaleProductCount;      // 在售
    private Integer offShelfProductCount;    // 已下架

    // 结算
    private BigDecimal pendingSettlement;    // 待结算金额
    private BigDecimal monthSettled;         // 本月已结

    // 趋势（近7天/30天）
    private List<DailyStats> dailyStats;
}

@Data
public class DailyStats {
    private String date;
    private Integer orderCount;
    private BigDecimal salesAmount;
    private BigDecimal refundAmount;
}
```

---

#### 🛍️ 商品管理

复用现有 `PmsProductController` 等，数据隔离拦截器自动限定 `shop_id`。

| 功能 | 现有Controller | 商户可用 | 改动 |
|------|---------------|---------|------|
| 商品列表/搜索 | `PmsProductController.list` | ✅ 自动隔离 | 拦截器追加 `shop_id` |
| 创建商品 | `PmsProductController.create` | ✅ | 自动注入 `shopId`，`verifyStatus=0` 待审核 |
| 编辑商品 | `PmsProductController.update` | ✅ | 校验该商品属于本店 |
| 上架/下架 | `PmsProductController.updatePublishStatus` | ✅ | 仅 `verifyStatus=1` 审核通过才能上架 |
| 删除商品 | `PmsProductController.updateDeleteStatus` | ✅ | 校验归属 |
| SKU管理 | `PmsSkuStockController` | ✅ | 通过 productId 校验归属 |
| 品牌选择 | `PmsBrandController.list` | ✅ 只读 | 商户不能增删品牌（一期） |
| 分类选择 | `PmsProductCategoryController.list` | ✅ 只读 | 商户不能增删分类 |
| 商品属性 | `PmsProductAttributeController` | ✅ 只读 | 平台统一管理 |
| 审核状态查看 | 新增接口 | ✅ | 商户可看到审核驳回原因 |

**商户端商品专属接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/product/list` | GET | 本店商品列表（含审核状态筛选） |
| `/shop/product/create` | POST | 创建商品（自动注入shopId + verifyStatus=0） |
| `/shop/product/update/{id}` | POST | 修改商品（校验归属 + 如果已审核通过修改后需重审） |
| `/shop/product/updatePublishStatus` | POST | 上下架（仅审核通过的商品）|
| `/shop/product/updateDeleteStatus` | POST | 删除商品（软删除，校验归属） |
| `/shop/product/{id}` | GET | 商品详情 |
| `/shop/product/audit/history/{id}` | GET | 查看审核记录/驳回原因 |

---

#### 📦 订单管理

复用 `OmsOrderController`，数据隔离拦截器限定只能看到本店子订单。

| 功能 | 现有Controller | 商户可用 | 改动 |
|------|---------------|---------|------|
| 订单列表 | `OmsOrderController.list` | ✅ 自动隔离 | 商户只看到 `shop_id=本店` 的子订单 |
| 订单详情 | `OmsOrderController.detail` | ✅ | 校验归属 |
| 发货 | `OmsOrderController.delivery` | ✅ | 只能对本店子订单发货 |
| 订单备注 | `OmsOrderController.updateNote` | ✅ | 校验归属 |
| 关闭订单 | `OmsOrderController.close` | ❌ 禁止 | 商户不能主动关闭订单，需平台操作 |
| 修改金额 | `OmsOrderController.updateMoneyInfo` | ❌ 禁止 | 多商户场景不允许商户改价 |

**商户端订单专属接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/order/list` | GET | 本店子订单列表（按状态/时间/订单号筛选） |
| `/shop/order/{id}` | GET | 子订单详情 |
| `/shop/order/delivery` | POST | 发货（批量支持） |
| `/shop/order/updateNote` | POST | 商户备注 |
| `/shop/order/stats` | GET | 订单统计（各状态数量） |
| `/shop/order/export` | GET | 订单导出（Excel） |

---

#### 🔙 售后管理

复用 `OmsOrderReturnApplyController`，隔离本店数据。

| 功能 | 说明 |
|------|------|
| 退货申请列表 | 仅本店的退货申请，按状态筛选 |
| 审核退货 | 商户确认退货（选择退货地址 → 本店地址）或驳回 |
| 确认收货 | 商户确认收到退货商品，完成退货流程 |
| 退货地址管理 | 管理本店的退货收货地址 |
| 平台介入 | 买家不满商户处理结果可申请平台仲裁（商户端只读） |

**商户端售后接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/returnApply/list` | GET | 本店退货申请列表 |
| `/shop/returnApply/{id}` | GET | 退货申请详情 |
| `/shop/returnApply/audit` | POST | 审核退货（通过/驳回 + 选退货地址） |
| `/shop/returnApply/confirmReceive` | POST | 确认收到退货商品 |
| `/shop/companyAddress/list` | GET | 本店退货地址列表 |
| `/shop/companyAddress/create` | POST | 新增退货地址 |
| `/shop/companyAddress/update/{id}` | POST | 修改退货地址 |
| `/shop/companyAddress/delete` | POST | 删除退货地址 |

---

#### 🎫 营销管理

| 功能 | 说明 |
|------|------|
| 店铺优惠券管理 | 创建/编辑/上下线本店优惠券 |
| 优惠券领取记录 | 查看本店券的领取/使用情况 |
| 店铺秒杀活动 | 创建/编辑本店秒杀活动 |
| 秒杀商品关联 | 选择本店商品参与秒杀 |

**商户端营销接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/coupon/list` | GET | 本店优惠券列表 |
| `/shop/coupon/create` | POST | 创建店铺券（自动注入shopId） |
| `/shop/coupon/update/{id}` | POST | 修改优惠券 |
| `/shop/coupon/{id}` | GET | 优惠券详情 |
| `/shop/coupon/delete/{id}` | POST | 删除优惠券 |
| `/shop/coupon/history/{couponId}` | GET | 领取/使用记录 |
| `/shop/flashPromotion/list` | GET | 本店秒杀活动列表 |
| `/shop/flashPromotion/create` | POST | 创建秒杀活动 |
| `/shop/flashPromotion/update/{id}` | POST | 修改秒杀活动 |
| `/shop/flashPromotion/productRelation/list` | GET | 秒杀商品列表 |
| `/shop/flashPromotion/productRelation/create` | POST | 添加秒杀商品 |

---

#### ⭐ 评价管理

| 功能 | 说明 |
|------|------|
| 评价列表 | 查看本店所有商品评价 |
| 回复评价 | 以商户身份回复买家评价 |
| 评价统计 | 好评率/差评率/评分分布 |

**商户端评价接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/comment/list` | GET | 本店评价列表（按商品/评分/时间筛选） |
| `/shop/comment/{id}` | GET | 评价详情 |
| `/shop/comment/reply` | POST | 回复评价 |
| `/shop/comment/stats` | GET | 评价统计（好评/中评/差评数 + 各星级分布） |

---

#### 💰 财务与结算

| 功能 | 说明 |
|------|------|
| 结算单列表 | 查看各周期结算单 |
| 结算单详情 | 查看含明细的结算单（各订单佣金、退款扣减） |
| 确认结算 | 商户确认金额无误 / 提出争议 |
| 交易流水 | 按日期查看每笔订单的交易明细 |
| 财务概览 | 累计销售/已结算/待结算/退款总览 |

**商户端财务接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/settlement/list` | GET | 结算单列表 |
| `/shop/settlement/{id}` | GET | 结算单详情 + 明细 |
| `/shop/settlement/confirm` | POST | 确认 / 争议 |
| `/shop/finance/overview` | GET | 财务总览面板 |
| `/shop/finance/tradeList` | GET | 交易流水（支持导出） |
| `/shop/finance/export` | GET | 导出结算单（Excel/PDF） |

**财务总览接口返回结构**:

```java
@Data
public class ShopFinanceOverview {
    private BigDecimal totalSales;          // 累计销售额
    private BigDecimal totalSettled;         // 累计已结算
    private BigDecimal pendingSettlement;    // 待结算
    private BigDecimal totalRefund;          // 累计退款
    private BigDecimal totalCommission;      // 累计佣金支出
    private BigDecimal thisMonthSales;       // 本月销售额
    private BigDecimal thisMonthSettled;     // 本月已结算
    private BigDecimal balance;             // 可提现余额（二期）
}
```

---

#### 📊 数据统计

| 功能 | 说明 |
|------|------|
| 销售统计 | 按日/周/月 维度的销售额、订单量、客单价 |
| 商品排行 | 按销量/销售额/浏览量排行的 Top N 商品 |
| 退款统计 | 退款金额、退款率、退款原因分布 |
| 客户分析 | 新客/老客占比、复购率（二期） |

**商户端统计接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/stats/sales` | GET | 销售统计（参数: startDate, endDate, granularity=day/week/month） |
| `/shop/stats/productRanking` | GET | 商品排行（参数: type=sales/amount/views, limit=10） |
| `/shop/stats/refund` | GET | 退款统计 |
| `/shop/stats/overview` | GET | 经营概况（汇总数据） |

**销售统计接口返回结构**:

```java
@Data
public class ShopSalesStats {
    private BigDecimal totalAmount;       // 总销售额
    private Integer totalOrders;          // 总订单数
    private BigDecimal avgOrderAmount;    // 客单价
    private Integer totalProductsSold;    // 售出商品数
    private BigDecimal refundRate;        // 退款率(%)
    private List<DailyStats> dailyStats;  // 按日明细
}

@Data
public class ProductRankingItem {
    private Long productId;
    private String productName;
    private String productPic;
    private Integer salesCount;      // 销量
    private BigDecimal salesAmount;  // 销售额
    private Integer viewCount;       // 浏览量
}
```

---

#### 🏪 店铺设置

| 功能 | 说明 |
|------|------|
| 店铺信息 | 修改店铺名称、Logo、横幅、简介 |
| 退货地址 | 管理退货寄回地址 |
| 运费模板 | 配置运费计算规则 |
| 结算账户 | 修改银行卡/结算信息 |
| 员工管理 | 添加/管理本店子账号（分配不同权限） |

**商户端店铺设置接口**:

| 接口 | 方法 | 说明 |
|------|------|------|
| `/shop/info` | GET | 获取店铺信息 |
| `/shop/info/update` | POST | 修改店铺基本信息 |
| `/shop/settlement/updateAccount` | POST | 修改结算账户 |
| `/shop/freightTemplate/list` | GET | 运费模板列表 |
| `/shop/freightTemplate/create` | POST | 创建运费模板 |
| `/shop/freightTemplate/update/{id}` | POST | 修改运费模板 |
| `/shop/freightTemplate/delete/{id}` | POST | 删除运费模板 |
| `/shop/staff/list` | GET | 本店员工列表 |
| `/shop/staff/create` | POST | 新增员工（创建 ums_admin 绑定本店 shop_id） |
| `/shop/staff/update/{id}` | POST | 修改员工信息 |
| `/shop/staff/updateStatus/{id}` | POST | 启用/禁用员工 |
| `/shop/staff/delete/{id}` | POST | 删除员工 |
| `/shop/staff/allocRole/{id}` | POST | 分配角色权限（仅限商户级角色） |

**员工角色限制**: 商户管理员只能创建 `ROLE_MERCHANT_OPS` 级别的子账号，不能创建 `ROLE_MERCHANT_ADMIN` 级别账号（需平台授权）。

---

### 9.3 商户后台菜单结构

```
商户后台菜单 (scope=2 仅商户可见)
│
├── 📊 工作台
│   └── 店铺概况
│
├── 🛍️ 商品
│   ├── 商品列表（含审核状态筛选）
│   ├── 发布商品
│   └── 审核记录
│
├── 📦 订单
│   ├── 订单列表（按状态标签页：待发货/已发货/已完成/已关闭）
│   └── 发货管理
│
├── 🔙 售后
│   ├── 退货申请
│   └── 退货地址管理
│
├── 🎫 营销
│   ├── 优惠券管理
│   ├── 领取记录
│   └── 秒杀活动
│
├── ⭐ 评价
│   ├── 评价列表
│   └── 评价统计
│
├── 💰 财务
│   ├── 财务概览
│   ├── 交易流水
│   └── 结算管理
│
├── 📊 数据
│   ├── 销售统计
│   ├── 商品排行
│   └── 退款统计
│
└── ⚙️ 设置
    ├── 店铺信息
    ├── 运费模板
    ├── 结算账户
    └── 员工管理
```

---

### 9.4 现有 31 个 Controller 与商户视角的映射关系

| 现有 Controller | 商户可用 | 商户权限 | 商户端改动 |
|----------------|---------|---------|-----------|
| `PmsProductController` | ✅ | CRUD（自动隔离） | 自动注入 shopId，审核流程拦截 |
| `PmsSkuStockController` | ✅ | CRUD | 校验 product 归属 |
| `PmsBrandController` | ✅ | **只读** | 商户只能选品牌，不能增删改 |
| `PmsProductCategoryController` | ✅ | **只读** | 商户只能选分类，不能增删改 |
| `PmsProductAttributeController` | ✅ | **只读** | 商户只能看属性定义 |
| `PmsProductAttributeCategoryController` | ✅ | **只读** | 同上 |
| `OmsOrderController` | ✅ | 查看/发货/备注 | 禁止关单/改价，自动隔离 |
| `OmsOrderReturnApplyController` | ✅ | 审核退货 | 自动隔离，审核下放商户 |
| `OmsOrderReturnReasonController` | ✅ | **只读** | 退货原因字典平台维护 |
| `OmsCompanyAddressController` | ✅ | CRUD（本店地址） | 自动隔离 |
| `OmsOrderSettingController` | ❌ | 禁止 | 订单超时设置平台全局管 |
| `SmsCouponController` | ✅ | CRUD（本店券） | 自动注入 shopId |
| `SmsCouponHistoryController` | ✅ | **只读** | 自动隔离 |
| `SmsFlashPromotionController` | ✅ | CRUD（本店活动） | 自动注入 shopId |
| `SmsFlashPromotionSessionController` | ✅ | **只读** | 场次平台统一管理 |
| `SmsFlashPromotionProductRelationController` | ✅ | CRUD | 校验商品归属 |
| `SmsHomeAdvertiseController` | ❌ | 禁止 | 首页广告平台管 |
| `SmsHomeBrandController` | ❌ | 禁止 | 首页品牌推荐平台管 |
| `SmsHomeNewProductController` | ❌ | 禁止 | 首页新品平台管 |
| `SmsHomeRecommendProductController` | ❌ | 禁止 | 首页推荐平台管 |
| `SmsHomeRecommendSubjectController` | ❌ | 禁止 | 首页专题平台管 |
| `CmsSubjectController` | ❌ | 禁止（一期） | CMS 平台管 |
| `CmsPrefrenceAreaController` | ❌ | 禁止 | 偏好区域平台管 |
| `UmsAdminController` | ⚠️ 部分 | 本店员工管理 | 只能管本店 shop_id 的 admin |
| `UmsRoleController` | ⚠️ 部分 | **只读**（商户级角色） | 只看到 MERCHANT_* 角色 |
| `UmsMenuController` | ❌ | 禁止 | 菜单平台统一配置 |
| `UmsResourceController` | ❌ | 禁止 | 资源定义平台管 |
| `UmsResourceCategoryController` | ❌ | 禁止 | 同上 |
| `UmsMemberLevelController` | ❌ | 禁止 | 会员等级平台管 |
| `OssController` | ✅ | 上传文件 | 复用，建议按 shop 隔离 OSS 目录 |
| `MinioController` | ✅ | 上传文件 | 同上 |

---

### 9.5 商户端接口与平台端接口路由设计

**路由规范**:

```
平台端接口:  /admin/**    (现有接口前缀不变)
商户端接口:  /shop/**     (新增统一前缀)
共用接口:    /common/**   (品牌列表、分类列表、文件上传等只读接口)
```

**安全拦截**:

```java
// MallSecurityConfig 中新增规则
@Override
protected void configure(HttpSecurity http) {
    // ...
    // 平台专属接口: 仅 shop_id = NULL 的管理员可访问
    .antMatchers("/merchant/**", "/admin/home/**", "/admin/menu/**")
        .hasRole("PLATFORM")
    // 商户专属接口: 仅 shop_id != NULL 的管理员可访问
    .antMatchers("/shop/**")
        .hasRole("MERCHANT")
    // 共用接口: 两种身份都可访问
    .antMatchers("/common/**")
        .authenticated()
}
```

---

### 9.6 商户子账号与员工管理

**场景**: 商户有客服、仓管、运营等不同岗位，需要不同权限的子账号。

**实现方式**: 复用 `ums_admin` + `ums_role` + `ums_admin_role_relation`

```
商户管理员 (ROLE_MERCHANT_ADMIN, shop_id=123)
├── 可创建本店子账号
├── 可分配商户级角色
└── 拥有本店全部权限

商户客服 (ROLE_MERCHANT_CS, shop_id=123)
├── 查看订单、售后处理
└── 不能操作商品、财务

商户仓管 (ROLE_MERCHANT_WAREHOUSE, shop_id=123)
├── 查看订单、发货操作
└── 不能操作商品上架、财务

商户运营 (ROLE_MERCHANT_OPS, shop_id=123)
├── 商品管理、营销管理
└── 不能操作发货、财务
```

**预置商户角色**:

| 角色 | 商品 | 订单 | 发货 | 售后 | 营销 | 评价 | 财务 | 设置 |
|------|------|------|------|------|------|------|------|------|
| `ROLE_MERCHANT_ADMIN` | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ | ✅ |
| `ROLE_MERCHANT_OPS` | ✅ | ✅ | ❌ | ✅ | ✅ | ✅ | ❌ | ❌ |
| `ROLE_MERCHANT_WAREHOUSE` | ❌ | ✅ | ✅ | ❌ | ❌ | ❌ | ❌ | ❌ |
| `ROLE_MERCHANT_CS` | ❌ | ✅ | ❌ | ✅ | ❌ | ✅ | ❌ | ❌ |

**安全约束**:

- 商户管理员只能查看/管理 `shop_id = 本店` 的 admin 记录
- 商户管理员创建的子账号自动继承 `shop_id`
- 商户管理员**不能**给子账号分配 `ROLE_PLATFORM_*` 或 `ROLE_SUPER_ADMIN` 角色
- 商户管理员**不能**修改自己的 `shop_id`

---

### 9.7 商户后台在实施计划中的分布

```
Phase 1 — 包含:
  ✅ 商户登录/认证
  ✅ 店铺信息管理
  ✅ 基础工作台（空数据面板）
  ✅ 数据隔离机制
  ✅ 菜单结构 + scope 过滤

Phase 2 — 包含:
  ✅ 商品管理全套（CRUD + 审核）
  ✅ 商品审核状态查看

Phase 3 — 包含:
  ✅ 订单管理全套（列表/详情/发货）
  ✅ 购物车商户分组展示
  ✅ 运费模板管理

Phase 4 — 包含:
  ✅ 售后管理全套
  ✅ 退货地址管理
  ✅ 评价管理 + 回复

Phase 5 — 包含:
  ✅ 优惠券管理全套
  ✅ 秒杀活动管理

Phase 6 — 包含:
  ✅ 财务概览
  ✅ 结算管理
  ✅ 交易流水

Phase 7 — 包含:
  ✅ 数据统计全套
  ✅ 员工管理
  ✅ 工作台完整数据
```

---

## 十、补充问题与优化建议

### 10.1 数据库设计补充

#### 10.1.1 结算表字段扩展

```sql
-- 结算表补充字段
ALTER TABLE `oms_shop_settlement` ADD COLUMN:
  `bill_id` varchar(64) DEFAULT NULL COMMENT '账单ID(微信/支付宝)',
  `payment_method` varchar(32) DEFAULT NULL COMMENT '打款方式: BANK/WECHAT/ALIPAY',
  `bank_transaction_no` varchar(64) DEFAULT NULL COMMENT '银行流水号',
  `created_by` bigint(20) DEFAULT NULL COMMENT '创建人ID',
  `confirmed_by` bigint(20) DEFAULT NULL COMMENT '确认人ID',
  `paid_by` bigint(20) DEFAULT NULL COMMENT '打款人ID';
```

#### 10.1.2 商户入驻资质扩展

```sql
ALTER TABLE `ums_merchant_apply` ADD COLUMN:
  `industry_license_pics` varchar(1000) DEFAULT NULL,
  `industry_license_types` varchar(256) DEFAULT NULL;
```

#### 10.1.3 运费模板扩展

```sql
ALTER TABLE `pms_shop_freight_template` ADD COLUMN:
  `delivery_type` varchar(32) DEFAULT 'EXPRESS',
  `delivery_time` int(4) DEFAULT 3,
  `is_poor_support` int(1) DEFAULT 0;

ALTER TABLE `sms_flash_promotion_product_relation` ADD COLUMN:
  `flash_stock` int(11) DEFAULT 0;
```

---

### 10.2 核心业务逻辑补充

#### 10.2.1 跨店满免运费逻辑

问题: 各子订单分开计算可能无法触发包邮条件

建议: 增加全局满免运费阈值判断

#### 10.2.2 部分取消订单逻辑

问题: 用户只想取消部分子订单

建议: 允许单独取消子订单，释放库存，退还优惠券/积分

#### 10.2.3 秒杀库存分片逻辑

问题: 同一商品多活动库存冲突

建议: 增加独立库存字段 `flash_stock`

---

### 10.3 权限与安全补充

#### 10.3.1 操作审计日志表

```sql
CREATE TABLE `ums_admin_operation_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `shop_id` bigint(20) DEFAULT NULL,
  `operator_id` bigint(20) NOT NULL,
  `operator_type` int(1) NOT NULL,
  `operation` varchar(64) NOT NULL,
  `target_type` varchar(32) NOT NULL,
  `target_id` bigint(20) NOT NULL,
  `detail` varchar(1024) DEFAULT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`)
);
```

#### 10.3.2 商户子账号密码策略

建议: 密码强度8位以上+字母+数字、首次登录强制改密、90天有效期

```sql
ALTER TABLE `ums_admin` ADD COLUMN:
  `password_change_required` int(1) DEFAULT 0,
  `password_expire_date` datetime DEFAULT NULL,
  `last_password_change_time` datetime DEFAULT NULL;
```

#### 10.3.3 JOIN查询数据隔离

建议: 复杂JOIN查询在DAO层手动加shop_id条件

---

### 10.4 结算系统完善

#### 10.4.1 结算方式配置

```sql
ALTER TABLE `ums_shop` ADD COLUMN:
  `settlement_type` int(1) DEFAULT 0 COMMENT '0-自动结算 1-手动申请',
  `settlement_min_amount` decimal(10,2) DEFAULT 0.00;
```

#### 10.4.2 退款时结算扣减逻辑

已结算订单退款: 生成扣款单(oms_shop_deduction)
未结算订单退款: 从待结算金额中直接扣减

```sql
CREATE TABLE `oms_shop_deduction` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `shop_id` bigint(20) NOT NULL,
  `order_id` bigint(20) NOT NULL,
  `refund_amount` decimal(10,2) NOT NULL,
  `type` int(1) NOT NULL COMMENT '1-退款扣款 2-平台罚款',
  `status` int(1) DEFAULT 0 COMMENT '0-待确认 1-已确认 2-已申诉',
  PRIMARY KEY (`id`)
);
```

---

### 10.5 前端配套设计

#### 10.5.1 前端路由

平台端 /admin/**, 商户端 /shop/**, 店铺首页 /shop/:shopId

#### 10.5.2 菜单权限

前端根据scope字段动态渲染菜单

#### 10.5.3 订单拆分展示

购物车确认页按店铺分组展示

---

### 10.6 测试策略

| 测试类型 | 覆盖范围 |
|----------|----------|
| 单元测试 | 数据隔离拦截器、运费计算、订单拆分 |
| 接口测试 | /shop/** 接口权限校验 |
| 集成测试 | 完整下单流程 |
| 性能测试 | 拦截器对查询性能影响 |
| 数据迁移测试 | shop_id=0迁移脚本 |
| E2E测试 | 完整用户旅程 |

---

### 10.7 优先级调整

🔴 高优先级(Phase1-2): 结算扣款单、审计日志、前端路由、密码策略

🟡 中优先级(Phase3-4): 部分取消、跨店满免、秒杀库存

🟢 低优先级(Phase5+): 行业资质、配送时效、多仓库

---

## 十一、版本历史

| 版本 | 日期 | 修改内容 |
|------|------|----------|
| v1.0 | 2026-03-02 | 初始版本 |
| v1.1 | 2026-03-02 | 商户管理后台完整设计 |
| v1.2 | 补充问题与优化建议 |
