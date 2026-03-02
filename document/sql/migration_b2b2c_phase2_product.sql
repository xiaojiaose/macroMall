-- ----------------------------
-- B2B2C Multi-Merchant Migration - Phase 2: Product Multi-Merchant
-- Date: 2026-03-02
-- ----------------------------

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Add shop_id to pms_product
-- ----------------------------
ALTER TABLE `pms_product` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID' AFTER `delete_status`;
ALTER TABLE `pms_product` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to pms_product_category
-- ----------------------------
ALTER TABLE `pms_product_category` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID(平台类目为NULL)' AFTER `level`;
ALTER TABLE `pms_product_category` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to pms_brand
-- ----------------------------
ALTER TABLE `pms_brand` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID(平台品牌为NULL)' AFTER `show_status`;
ALTER TABLE `pms_brand` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to pms_sku_stock
-- ----------------------------
ALTER TABLE `pms_sku_stock` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID' AFTER `id`;
ALTER TABLE `pms_sku_stock` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to pms_product_attribute
-- ----------------------------
ALTER TABLE `pms_product_attribute` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID' AFTER `product_attribute_category_id`;
ALTER TABLE `pms_product_attribute` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to pms_product_attribute_value
-- ----------------------------
ALTER TABLE `pms_product_attribute_value` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID' AFTER `id`;
ALTER TABLE `pms_product_attribute_value` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to oms_order (already exists from Phase 1, verify)
-- ----------------------------
-- Note: oms_order should already have shop_id from previous migration

-- ----------------------------
-- Add shop_id to oms_order_item
-- ----------------------------
ALTER TABLE `oms_order_item` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID' AFTER `order_id`;
ALTER TABLE `oms_order_item` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to oms_cart_item
-- ----------------------------
ALTER TABLE `oms_cart_item` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID' AFTER `product_id`;
ALTER TABLE `oms_cart_item` ADD INDEX `idx_shop_id`(`shop_id`);

-- ----------------------------
-- Add shop_id to sms_coupon
-- ----------------------------
ALTER TABLE `sms_coupon` ADD COLUMN `shop_id` bigint(20) NULL DEFAULT NULL COMMENT '所属店铺ID(平台优惠券为NULL)' AFTER `type`;
ALTER TABLE `sms_coupon` ADD INDEX `idx_shop_id`(`shop_id`);

SET FOREIGN_KEY_CHECKS = 1;
