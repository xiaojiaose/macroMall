-- ----------------------------
-- B2B2C Multi-Merchant Migration - Phase 3: Order Split & Shipping
-- Date: 2026-03-02
-- ----------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for oms_order_split
-- 子订单表(拆单后生成,一个店铺一个子订单)
-- ----------------------------
DROP TABLE IF EXISTS `oms_order_split`;
CREATE TABLE `oms_order_split` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '子订单ID',
  `split_no` varchar(50) NOT NULL COMMENT '子订单编号',
  `order_id` bigint(20) NOT NULL COMMENT '父订单ID',
  `order_no` varchar(50) NOT NULL COMMENT '父订单编号',
  `shop_id` bigint(20) NOT NULL COMMENT '店铺ID',
  `shop_name` varchar(100) NULL DEFAULT NULL COMMENT '店铺名称',
  `member_id` bigint(20) NOT NULL COMMENT '会员ID',
  `total_amount` decimal(10,2) NOT NULL COMMENT '订单总金额',
  `pay_amount` decimal(10,2) NOT NULL COMMENT '实付金额',
  `freight_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '运费金额',
  `discount_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '优惠金额',
  `coupon_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '优惠券金额',
  `bill_content` varchar(500) NULL DEFAULT NULL COMMENT '发票信息',
  `note` varchar(500) NULL DEFAULT NULL COMMENT '订单备注',
  `confirm_status` int(1) NULL DEFAULT NULL COMMENT '确认收货状态: 0->未确认, 1->已确认',
  `delete_status` int(1) NULL DEFAULT NULL COMMENT '删除状态: 0->未删除, 1->已删除',
  `payment_time` datetime NULL DEFAULT NULL COMMENT '支付时间',
  `delivery_time` datetime NULL DEFAULT NULL COMMENT '发货时间',
  `receive_time` datetime NULL DEFAULT NULL COMMENT '收货时间',
  `comment_time` datetime NULL DEFAULT NULL COMMENT '评价时间',
  `split_status` int(1) NOT NULL DEFAULT 1 COMMENT '拆单状态: 1-待拆单, 2-已拆单, 3-拆单失败',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_split_no`(`split_no`) USING BTREE COMMENT '子订单编号唯一',
  INDEX `idx_order_id`(`order_id`) USING BTREE COMMENT '父订单ID索引',
  INDEX `idx_shop_id`(`shop_id`) USING BTREE COMMENT '店铺ID索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='子订单表(拆单后生成)' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for oms_order_item_split
-- 子订单商品表
-- ----------------------------
DROP TABLE IF EXISTS `oms_order_item_split`;
CREATE TABLE `oms_order_item_split` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `order_item_id` bigint(20) NOT NULL COMMENT '原订单商品ID',
  `split_id` bigint(20) NOT NULL COMMENT '子订单ID',
  `product_id` bigint(20) NULL DEFAULT NULL COMMENT '商品ID',
  `product_pic` varchar(255) NULL DEFAULT NULL COMMENT '商品图片',
  `product_name` varchar(200) NULL DEFAULT NULL COMMENT '商品名称',
  `product_brand` varchar(200) NULL DEFAULT NULL COMMENT '商品品牌',
  `product_sn` varchar(64) NULL DEFAULT NULL COMMENT '商品SN',
  `price` decimal(10,2) NULL DEFAULT NULL COMMENT '单价',
  `quantity` int(4) NULL DEFAULT NULL COMMENT '数量',
  `total_price` decimal(10,2) NULL DEFAULT NULL COMMENT '小计金额',
  `sp1` varchar(100) NULL DEFAULT NULL COMMENT '商品规格参数1',
  `sp2` varchar(100) NULL DEFAULT NULL COMMENT '商品规格参数2',
  `sp3` varchar(100) NULL DEFAULT NULL COMMENT '商品规格参数3',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_split_id`(`split_id`) USING BTREE COMMENT '子订单ID索引',
  INDEX `idx_order_item_id`(`order_item_id`) USING BTREE COMMENT '原订单商品ID索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='子订单商品表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for oms_shipping_template
-- 运费模板表
-- ----------------------------
DROP TABLE IF EXISTS `oms_shipping_template`;
CREATE TABLE `oms_shipping_template` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `shop_id` bigint(20) NOT NULL COMMENT '店铺ID',
  `name` varchar(100) NOT NULL COMMENT '模板名称',
  `charge_type` int(1) NOT NULL DEFAULT 1 COMMENT '计费方式: 1-按件数, 2-按重量, 3-按体积',
  `first_amount` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '首件/首重/首体积',
  `first_fee` decimal(10,2) NOT NULL DEFAULT 0.00 COMMENT '首费(元)',
  `continue_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '续件/续重/续体积',
  `continue_fee` decimal(10,2) NULL DEFAULT 0.00 COMMENT '续费(元)',
  `free_amount` decimal(10,2) NULL DEFAULT NULL COMMENT '包邮金额(满多少免运费)',
  `free_quantity` int(11) NULL DEFAULT NULL COMMENT '包邮件数(满多少件免运费)',
  `province_free` varchar(500) NULL DEFAULT NULL COMMENT '指定省份包邮(JSON数组)',
  `default_status` int(1) NULL DEFAULT 0 COMMENT '是否默认模板: 0-否, 1-是',
  `sort` int(11) NULL DEFAULT 0 COMMENT '排序',
  `status` int(1) NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_shop_id`(`shop_id`) USING BTREE COMMENT '店铺ID索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for oms_shipping_template_region
-- 运费模板指定地区表
-- ----------------------------
DROP TABLE IF EXISTS `oms_shipping_template_region`;
CREATE TABLE `oms_shipping_template_region` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `template_id` bigint(20) NOT NULL COMMENT '模板ID',
  `province_code` varchar(20) NULL DEFAULT NULL COMMENT '省份代码',
  `province_name` varchar(50) NULL DEFAULT NULL COMMENT '省份名称',
  `first_amount` decimal(10,2) NOT NULL COMMENT '首件/首重',
  `first_fee` decimal(10,2) NOT NULL COMMENT '首费',
  `continue_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '续件/续重',
  `continue_fee` decimal(10,2) NULL DEFAULT 0.00 COMMENT '续费',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_template_id`(`template_id`) USING BTREE COMMENT '模板ID索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='运费模板指定地区表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for oms_order_delivery
-- 订单配送信息表(每个子订单独立物流)
-- ----------------------------
DROP TABLE IF EXISTS `oms_order_delivery`;
CREATE TABLE `oms_order_delivery` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `order_id` bigint(20) NOT NULL COMMENT '父订单ID',
  `split_id` bigint(20) NULL DEFAULT NULL COMMENT '子订单ID(拆单后有值)',
  `shop_id` bigint(20) NOT NULL COMMENT '店铺ID',
  `delivery_company` varchar(64) NULL DEFAULT NULL COMMENT '物流公司',
  `delivery_no` varchar(64) NULL DEFAULT NULL COMMENT '物流单号',
  `delivery_time` datetime NULL DEFAULT NULL COMMENT '发货时间',
  `receive_time` datetime NULL DEFAULT NULL COMMENT '签收时间',
  `status` int(1) NULL DEFAULT 0 COMMENT '物流状态: 0-待发货, 1-运输中, 2-已发货, 3-已签收, 4-拒收',
  `track_info` text NULL COMMENT '物流轨迹(JSON)',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id`) USING BTREE COMMENT '订单ID索引',
  INDEX `idx_split_id`(`split_id`) USING BTREE COMMENT '子订单ID索引',
  INDEX `idx_delivery_no`(`delivery_no`) USING BTREE COMMENT '物流单号索引'
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='订单配送信息表' ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Add split related fields to oms_order
-- ----------------------------
ALTER TABLE `oms_order` ADD COLUMN `split_status` int(1) NULL DEFAULT 1 COMMENT '拆单状态: 1-待拆单, 2-已拆单, 3-拆单失败' AFTER `note`;
ALTER TABLE `oms_order` ADD COLUMN `split_time` datetime NULL DEFAULT NULL COMMENT '拆单时间' AFTER `split_status`;

-- ----------------------------
-- Add shipping related fields to oms_order
-- ----------------------------
ALTER TABLE `oms_order` ADD COLUMN `freight_amount` decimal(10,2) NULL DEFAULT 0.00 COMMENT '运费金额' AFTER `total_amount`;
ALTER TABLE `oms_order` ADD COLUMN `shipping_template_id` bigint(20) NULL DEFAULT NULL COMMENT '运费模板ID' AFTER `freight_amount`;

-- ----------------------------
-- Add delivery_status to oms_order (for multi-delivery tracking)
-- ----------------------------
ALTER TABLE `oms_order` ADD COLUMN `delivery_status` int(1) NULL DEFAULT 0 COMMENT '整体配送状态: 0-未发货, 1-部分发货, 2-全部发货' AFTER `shipping_template_id`;

SET FOREIGN_KEY_CHECKS = 1;
