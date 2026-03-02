-- ===============================================
-- B2B2C Phase 4: 售后+评价
-- ===============================================

-- -------------------------------------------------
-- 4.1 售后管理 - 退货申请加 shop_id
-- -------------------------------------------------
ALTER TABLE oms_order_return_apply ADD COLUMN shop_id BIGINT(20) DEFAULT NULL COMMENT '店铺ID' AFTER id;
ALTER TABLE oms_order_return_apply ADD INDEX idx_shop_id (shop_id);

-- 退货日志表
CREATE TABLE IF NOT EXISTS oms_order_return_log (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    return_apply_id BIGINT(20) NOT NULL COMMENT '退货申请ID',
    shop_id BIGINT(20) DEFAULT NULL COMMENT '店铺ID',
    operate_type VARCHAR(50) NOT NULL COMMENT '操作类型: submit-提交, receive-确认收货, reject-拒绝, refund-退款, complete-完成',
    operate_status TINYINT(1) NOT NULL COMMENT '操作状态: 0-待处理, 1-成功, 2-失败',
    operate_amount DECIMAL(10,2) DEFAULT NULL COMMENT '涉及金额',
    operate_detail VARCHAR(500) DEFAULT NULL COMMENT '操作详情',
    operator_id BIGINT(20) DEFAULT NULL COMMENT '操作人ID',
    operator_name VARCHAR(100) DEFAULT NULL COMMENT '操作人姓名',
    operator_type TINYINT(1) DEFAULT NULL COMMENT '操作人类型: 1-平台, 2-商户, 3-会员',
    ip_address VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_return_apply_id (return_apply_id),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退货日志';

-- -------------------------------------------------
-- 4.2 评价管理 - 商品评价
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS pms_product_review (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    product_id BIGINT(20) NOT NULL COMMENT '商品ID',
    product_sku_id BIGINT(20) DEFAULT NULL COMMENT '商品SKU ID',
    order_id BIGINT(20) DEFAULT NULL COMMENT '订单ID',
    order_item_id BIGINT(20) DEFAULT NULL COMMENT '订单商品ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    member_nickname VARCHAR(100) DEFAULT NULL COMMENT '会员昵称',
    star_score TINYINT(1) NOT NULL DEFAULT 5 COMMENT '评分: 1-5星',
    review_content TEXT COMMENT '评价内容',
    review_pics VARCHAR(2000) DEFAULT NULL COMMENT '评价图片,多个逗号分隔',
    is_show TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否显示: 0-隐藏, 1-显示',
    reply_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '回复状态: 0-未回复, 1-已回复',
    reply_content TEXT COMMENT '商家回复内容',
    reply_time DATETIME DEFAULT NULL COMMENT '商家回复时间',
    shop_id_reply BIGINT(20) DEFAULT NULL COMMENT '回复店铺ID',
    reply_member_id BIGINT(20) DEFAULT NULL COMMENT '回复人ID',
    delete_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除状态: 0-未删除, 1-已删除',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_product_id (product_id),
    INDEX idx_order_id (order_id),
    INDEX idx_member_id (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品评价';

-- 店铺评价
CREATE TABLE IF NOT EXISTS ums_shop_review (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '被评价店铺ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    order_id BIGINT(20) DEFAULT NULL COMMENT '订单ID',
    member_nickname VARCHAR(100) DEFAULT NULL COMMENT '会员昵称',
    total_score TINYINT(1) NOT NULL DEFAULT 5 COMMENT '总评分: 1-5星',
    description_score TINYINT(1) NOT NULL DEFAULT 5 COMMENT '描述评分: 1-5星',
    service_score TINYINT(1) NOT NULL DEFAULT 5 COMMENT '服务评分: 1-5星',
    logistics_score TINYINT(1) NOT NULL DEFAULT 5 COMMENT '物流评分: 1-5星',
    review_content TEXT COMMENT '评价内容',
    review_pics VARCHAR(2000) DEFAULT NULL COMMENT '评价图片,多个逗号分隔',
    is_show TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否显示: 0-隐藏, 1-显示',
    reply_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '回复状态: 0-未回复, 1-已回复',
    reply_content TEXT COMMENT '商家回复内容',
    reply_time DATETIME DEFAULT NULL COMMENT '商家回复时间',
    delete_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '删除状态: 0-未删除, 1-已删除',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_member_id (member_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺评价';

-- 评价点赞
CREATE TABLE IF NOT EXISTS pms_product_review_like (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    review_id BIGINT(20) NOT NULL COMMENT '评价ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_review_member (review_id, member_id),
    INDEX idx_member_id (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价点赞';
