-- ----------------------------
-- B2B2C Multi-Merchant Migration - Phase 1: Merchant Management Foundation
-- Date: 2026-03-02
-- ----------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for ums_shop
-- ----------------------------
DROP TABLE IF EXISTS `ums_shop`;
CREATE TABLE `ums_shop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '店铺ID',
  `shop_name` varchar(100) NOT NULL COMMENT '店铺名称',
  `shop_code` varchar(50) NOT NULL COMMENT '店铺编码(唯一)',
  `shop_type` int(1) NULL DEFAULT 1 COMMENT '店铺类型: 1-旗舰店, 2-专卖店, 3-专营店, 4-普通店',
  `logo` varchar(500) NULL DEFAULT NULL COMMENT '店铺Logo',
  `banner` varchar(1000) NULL DEFAULT NULL COMMENT '店铺横幅',
  `description` text NULL COMMENT '店铺简介',
  `contact_name` varchar(50) NULL DEFAULT NULL COMMENT '联系人姓名',
  `contact_phone` varchar(20) NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) NULL DEFAULT NULL COMMENT '联系邮箱',
  `province` varchar(20) NULL DEFAULT NULL COMMENT '所在省份',
  `city` varchar(20) NULL DEFAULT NULL COMMENT '所在城市',
  `district` varchar(20) NULL DEFAULT NULL COMMENT '所在区/县',
  `address` varchar(200) NULL DEFAULT NULL COMMENT '详细地址',
  `longitude` decimal(10,6) NULL DEFAULT NULL COMMENT '经度',
  `latitude` decimal(10,6) NULL DEFAULT NULL COMMENT '纬度',
  `business_license` varchar(200) NULL DEFAULT NULL COMMENT '营业执照图片URL',
  `id_card_front` varchar(200) NULL DEFAULT NULL COMMENT '身份证正面',
  `id_card_back` varchar(200) NULL DEFAULT NULL COMMENT '身份证背面',
  `shop_status` int(1) NOT NULL DEFAULT 0 COMMENT '店铺状态: 0-关闭, 1-营业, 2-冻结, 3-待审核, 4-清退中, 5-已清退',
  `account_status` int(1) NOT NULL DEFAULT 1 COMMENT '账号状态: 0-禁用, 1-启用',
  `frozen_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '冻结金额(保证金)',
  `commission_rate` decimal(5,2) NULL DEFAULT 0.00 COMMENT '抽成比例(%)',
  `settlement_cycle` int(1) NULL DEFAULT 7 COMMENT '结算周期(天)',
  `shop_level` int(1) NULL DEFAULT 1 COMMENT '店铺等级: 1-普通, 2-优质, 3-金牌, 4-钻石',
  `open_time` datetime NULL DEFAULT NULL COMMENT '开店时间',
  `close_time` datetime NULL DEFAULT NULL COMMENT '关店时间',
  `sort` int(11) NULL DEFAULT 0 COMMENT '排序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  `note` varchar(500) NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_shop_code`(`shop_code`) USING BTREE COMMENT '店铺编码唯一索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='店铺表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for ums_merchant_apply
-- ----------------------------
DROP TABLE IF EXISTS `ums_merchant_apply`;
CREATE TABLE `ums_merchant_apply` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `apply_no` varchar(50) NOT NULL COMMENT '申请编号',
  `shop_name` varchar(100) NOT NULL COMMENT '申请店铺名称',
  `shop_code` varchar(50) NOT NULL COMMENT '申请店铺编码',
  `shop_type` int(1) NULL DEFAULT 1 COMMENT '店铺类型: 1-旗舰店, 2-专卖店, 3-专营店, 4-普通店',
  `apply_type` int(1) NULL DEFAULT 1 COMMENT '申请类型: 1-新入驻, 2-续期, 3-升级',
  `applier_name` varchar(50) NULL DEFAULT NULL COMMENT '申请人姓名',
  `applier_phone` varchar(20) NULL DEFAULT NULL COMMENT '申请人电话',
  `applier_email` varchar(100) NULL DEFAULT NULL COMMENT '申请人邮箱',
  `applier_id_card` varchar(20) NULL DEFAULT NULL COMMENT '申请人身份证号',
  `company_name` varchar(200) NULL DEFAULT NULL COMMENT '公司名称(企业入驻)',
  `company_phone` varchar(20) NULL DEFAULT NULL COMMENT '公司电话',
  `business_license_no` varchar(50) NULL DEFAULT NULL COMMENT '营业执照号',
  `business_license` varchar(200) NULL DEFAULT NULL COMMENT '营业执照图片URL',
  `id_card_front` varchar(200) NULL DEFAULT NULL COMMENT '身份证正面',
  `id_card_back` varchar(200) NULL DEFAULT NULL COMMENT '身份证背面',
  `province` varchar(20) NULL DEFAULT NULL COMMENT '所在省份',
  `city` varchar(20) NULL DEFAULT NULL COMMENT '所在城市',
  `district` varchar(20) NULL DEFAULT NULL COMMENT '所在区/县',
  `address` varchar(200) NULL DEFAULT NULL COMMENT '详细地址',
  `bank_name` varchar(100) NULL DEFAULT NULL COMMENT '开户银行',
  `bank_account` varchar(50) NULL DEFAULT NULL COMMENT '银行账号',
  `bank_holder` varchar(50) NULL DEFAULT NULL COMMENT '持卡人姓名',
  `apply_status` int(1) NOT NULL DEFAULT 0 COMMENT '申请状态: 0-待审核, 1-审核通过, 2-审核拒绝, 3-已撤回',
  `reject_reason` varchar(500) NULL DEFAULT NULL COMMENT '拒绝原因',
  `apply_remark` varchar(500) NULL DEFAULT NULL COMMENT '申请备注',
  `auditor_id` bigint(20) NULL DEFAULT NULL COMMENT '审核人ID',
  `auditor_name` varchar(50) NULL DEFAULT NULL COMMENT '审核人姓名',
  `audit_time` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `audit_remark` varchar(500) NULL DEFAULT NULL COMMENT '审核备注',
  `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '关联店铺ID(审核通过后)',
  `admin_user_id` bigint(20) NULL DEFAULT NULL COMMENT '关联管理员ID(审核通过后创建)',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_apply_no`(`apply_no`) USING BTREE COMMENT '申请编号唯一索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='商户入驻申请表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for ums_shop_log
-- ----------------------------
DROP TABLE IF EXISTS `ums_shop_log`;
CREATE TABLE `ums_shop_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `shop_id` bigint(20) NOT NULL COMMENT '店铺ID',
  `shop_name` varchar(100) NULL DEFAULT NULL COMMENT '店铺名称',
  `operate_type` varchar(30) NOT NULL COMMENT '操作类型: apply-申请, approve-审核通过, reject-审核拒绝, freeze-冻结, unfreeze-解冻, close-关闭, reopen-重开, upgrade-升级, withdraw-提现',
  `operate_status` int(1) NOT NULL COMMENT '操作状态: 0-待处理, 1-成功, 2-失败',
  `operate_amount` decimal(10,2) NULL DEFAULT NULL COMMENT '涉及金额(如有)',
  `operate_detail` varchar(500) NULL DEFAULT NULL COMMENT '操作详情',
  `operator_id` bigint(20) NULL DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(50) NULL DEFAULT NULL COMMENT '操作人姓名',
  `operator_type` int(1) NULL DEFAULT 1 COMMENT '操作人类型: 1-平台, 2-商户, 3-系统',
  `ip_address` varchar(50) NULL DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_shop_id`(`shop_id`) USING BTREE COMMENT '店铺ID索引',
  INDEX `idx_create_time`(`create_time`) USING BTREE COMMENT '创建时间索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='商户操作日志表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Add shop_id to ums_admin
-- ----------------------------
ALTER TABLE `ums_admin` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID(NULL表示平台用户)' AFTER `status`;
ALTER TABLE `ums_admin` ADD INDEX `idx_shop_id`(`shop_id`);

INSERT INTO `ums_role` VALUES (10, 'ROLE_MERCHANT_ADMIN', '商户管理员-拥有店铺所有权限', 0, NOW(), 1, 100);
INSERT INTO `ums_role` VALUES (11, 'ROLE_MERCHANT_OPS', '商户运营-负责商品上下架和订单处理', 0, NOW(), 1, 99);
INSERT INTO `ums_role` VALUES (12, 'ROLE_MERCHANT_FINANCE', '商户财务-负责财务结算和提现', 0, NOW(), 1, 98);
INSERT INTO `ums_role` VALUES (13, 'ROLE_MERCHANT_WAREHOUSE', '商户仓库-负责发货和库存管理', 0, NOW(), 1, 97);

-- ----------------------------
-- Add scope field to ums_menu
-- ----------------------------
ALTER TABLE `ums_menu` ADD COLUMN `scope` int(1) NULL DEFAULT 0 COMMENT '菜单可见范围: 0-平台, 1-商户, 2-平台+商户' AFTER `hidden`;
ALTER TABLE `ums_menu` ADD INDEX `idx_scope`(`scope`);
SET FOREIGN_KEY_CHECKS = 1;
