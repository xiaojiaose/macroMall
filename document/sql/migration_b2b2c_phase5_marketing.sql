-- ===============================================
-- B2B2C Phase 5: 营销多商户化
-- ===============================================

-- -------------------------------------------------
-- 5.1 优惠券活动 (sms_coupon 已有 shop_id)
-- -------------------------------------------------
-- 优惠券使用记录表
CREATE TABLE IF NOT EXISTS sms_coupon_use_record (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    coupon_id BIGINT(20) NOT NULL COMMENT '优惠券ID',
    shop_id BIGINT(20) DEFAULT NULL COMMENT '店铺ID(冗余)',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    order_id BIGINT(20) DEFAULT NULL COMMENT '订单ID',
    use_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '使用状态: 0-未使用, 1-已使用, 2-已过期',
    use_time DATETIME DEFAULT NULL COMMENT '使用时间',
    order_id_used BIGINT(20) DEFAULT NULL COMMENT '关联订单ID',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_coupon_id (coupon_id),
    INDEX idx_member_id (member_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券使用记录';

-- -------------------------------------------------
-- 5.2 限时抢购 (sms_flash_promotion 已有 shop_id)
-- -------------------------------------------------
-- 限时场次表
CREATE TABLE IF NOT EXISTS sms_flash_promotion_session (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) DEFAULT NULL COMMENT '店铺ID(平台活动为NULL)',
    name VARCHAR(100) NOT NULL COMMENT '场次名称,如: 10:00场',
    start_time TIME NOT NULL COMMENT '开始时间',
    end_time TIME NOT NULL COMMENT '结束时间',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限时抢购场次';

-- 限时商品表
CREATE TABLE IF NOT EXISTS sms_flash_promotion_product (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    flash_promotion_id BIGINT(20) NOT NULL COMMENT '限时活动ID',
    flash_promotion_session_id BIGINT(20) NOT NULL COMMENT '场次ID',
    flash_promotion_price DECIMAL(10,2) NOT NULL COMMENT '限时抢购价格',
    flash_promotion_count INT(11) NOT NULL DEFAULT 0 COMMENT '限购数量',
    flash_promotion_limit INT(11) NOT NULL DEFAULT 1 COMMENT '每人限购数量',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_flash_promotion_id (flash_promotion_id),
    INDEX idx_flash_promotion_session_id (flash_promotion_session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限时商品';

-- -------------------------------------------------
-- 5.3 拼团活动
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS sms_group_activity (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    name VARCHAR(200) NOT NULL COMMENT '活动名称',
    product_id BIGINT(20) NOT NULL COMMENT '商品ID',
    product_sku_id BIGINT(20) DEFAULT NULL COMMENT '商品SKU ID',
    group_price DECIMAL(10,2) NOT NULL COMMENT '拼团价格',
    original_price DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    group_stock INT(11) NOT NULL DEFAULT 0 COMMENT '拼团总库存',
    group_count INT(11) NOT NULL DEFAULT 2 COMMENT '成团人数',
    group_duration INT(11) NOT NULL DEFAULT 24 COMMENT '拼团有效期(小时)',
    success_count INT(11) DEFAULT 0 COMMENT '已成功成团数',
    person_count INT(11) DEFAULT 0 COMMENT '已参与人数',
    status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '状态: 0-未开始, 1-进行中, 2-已结束, 3-已关闭',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_product_id (product_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动';

-- 拼团记录
CREATE TABLE IF NOT EXISTS sms_group_record (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    activity_id BIGINT(20) NOT NULL COMMENT '活动ID',
    group_no VARCHAR(64) NOT NULL COMMENT '团编号',
    leader_id BIGINT(20) NOT NULL COMMENT '团长ID',
    leader_name VARCHAR(100) DEFAULT NULL COMMENT '团长昵称',
    member_id BIGINT(20) NOT NULL COMMENT '参团会员ID',
    member_name VARCHAR(100) DEFAULT NULL COMMENT '会员昵称',
    member_avatar VARCHAR(500) DEFAULT NULL COMMENT '会员头像',
    status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '状态: 0-拼团中, 1-拼团成功, 2-拼团失败',
    order_id BIGINT(20) DEFAULT NULL COMMENT '订单ID',
    expire_time DATETIME DEFAULT NULL COMMENT '过期时间',
    success_time DATETIME DEFAULT NULL COMMENT '成功时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_activity_id (activity_id),
    INDEX idx_group_no (group_no),
    INDEX idx_member_id (member_id),
    INDEX idx_leader_id (leader_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团记录';

-- -------------------------------------------------
-- 5.4 会员等级与权益
-- -------------------------------------------------
-- 会员等级表
CREATE TABLE IF NOT EXISTS ums_member_level (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '等级名称',
    growth_point INT(11) NOT NULL DEFAULT 0 COMMENT '成长值要求',
    discount DECIMAL(10,2) NOT NULL DEFAULT 100.00 COMMENT '折扣(1-100)',
    icon VARCHAR(500) DEFAULT NULL COMMENT '等级图标',
    birthday_gift TINYINT(1) NOT NULL DEFAULT 1 COMMENT '生日礼包: 0-否, 1-是',
    coupon_count INT(11) DEFAULT 0 COMMENT '优惠券数量',
    description VARCHAR(500) DEFAULT NULL COMMENT '等级描述',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级';

-- 会员权益表
CREATE TABLE IF NOT EXISTS ums_member_benefit (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '权益名称',
    benefit_type VARCHAR(50) NOT NULL COMMENT '权益类型: discount-折扣, coupon-优惠券, freight-免运费, point-积分, gift-礼品',
    benefit_value VARCHAR(200) DEFAULT NULL COMMENT '权益值(JSON)',
    level_ids VARCHAR(200) DEFAULT NULL COMMENT '适用等级ID,多个逗号分隔',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员权益';

-- -------------------------------------------------
-- 5.5 满减/满折活动
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS sms_full_reduce (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    name VARCHAR(200) NOT NULL COMMENT '活动名称',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    type TINYINT(1) NOT NULL DEFAULT 1 COMMENT '类型: 1-满减, 2-满折',
    meet_amount DECIMAL(10,2) DEFAULT NULL COMMENT '满减门槛金额',
    reduce_amount DECIMAL(10,2) DEFAULT NULL COMMENT '减金额',
    discount_rate DECIMAL(5,2) DEFAULT NULL COMMENT '折扣率(1-100)',
    product_ids VARCHAR(1000) DEFAULT NULL COMMENT '适用商品ID,多个逗号分隔',
    product_category_ids VARCHAR(1000) DEFAULT NULL COMMENT '适用分类ID,多个逗号分隔',
    status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '状态: 0-未开始, 1-进行中, 2-已结束, 3-已关闭',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='满减满折活动';
