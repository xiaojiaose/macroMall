-- ===============================================
-- B2B2C Phase 6: 结算系统
-- ===============================================

-- -------------------------------------------------
-- 6.1 店铺结算账户
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_shop_settlement_account (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    account_type TINYINT(1) NOT NULL DEFAULT 1 COMMENT '账户类型: 1-银行卡, 2-支付宝, 3-微信',
    bank_name VARCHAR(100) DEFAULT NULL COMMENT '开户银行',
    bank_account VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    account_holder VARCHAR(100) DEFAULT NULL COMMENT '持卡人姓名',
    alipay_account VARCHAR(100) DEFAULT NULL COMMENT '支付宝账号',
    alipay_name VARCHAR(100) DEFAULT NULL COMMENT '支付宝实名',
    wechat_openid VARCHAR(100) DEFAULT NULL COMMENT '微信openid',
    is_default TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认: 0-否, 1-是',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_shop_id (shop_id),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺结算账户';

-- -------------------------------------------------
-- 6.2 订单结算记录
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS oms_order_settlement (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    order_id BIGINT(20) NOT NULL COMMENT '订单ID',
    order_no VARCHAR(64) DEFAULT NULL COMMENT '订单编号',
    split_id BIGINT(20) DEFAULT NULL COMMENT '子订单ID',
    split_no VARCHAR(64) DEFAULT NULL COMMENT '子订单编号',
    member_id BIGINT(20) DEFAULT NULL COMMENT '会员ID',
    order_amount DECIMAL(10,2) NOT NULL COMMENT '订单金额',
    freight_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '运费金额',
    coupon_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '优惠金额',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    commission_rate DECIMAL(5,2) DEFAULT 0.00 COMMENT '抽成比例(%)',
    commission_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '抽成金额',
    settlement_amount DECIMAL(10,2) NOT NULL COMMENT '结算金额',
    settlement_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '结算状态: 0-待结算, 1-已结算, 2-已取消',
    settlement_time DATETIME DEFAULT NULL COMMENT '结算时间',
    settlement_period INT(11) DEFAULT 7 COMMENT '结算周期(天)',
    expect_settlement_time DATETIME DEFAULT NULL COMMENT '预计结算时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_order_id (order_id),
    INDEX idx_split_id (split_id),
    INDEX idx_settlement_status (settlement_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单结算记录';

-- -------------------------------------------------
-- 6.3 提现申请
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_shop_withdraw_apply (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    shop_name VARCHAR(100) DEFAULT NULL COMMENT '店铺名称',
    apply_no VARCHAR(64) NOT NULL COMMENT '申请编号',
    apply_amount DECIMAL(10,2) NOT NULL COMMENT '申请金额',
    actual_amount DECIMAL(10,2) DEFAULT NULL COMMENT '实际到账金额',
    fee_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '手续费',
    account_type TINYINT(1) NOT NULL DEFAULT 1 COMMENT '提现方式: 1-银行卡, 2-支付宝, 3-微信',
    bank_name VARCHAR(100) DEFAULT NULL COMMENT '开户银行',
    bank_account VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    account_holder VARCHAR(100) DEFAULT NULL COMMENT '持卡人姓名',
    alipay_account VARCHAR(100) DEFAULT NULL COMMENT '支付宝账号',
    apply_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '申请状态: 0-待审核, 1-审核通过, 2-审核拒绝, 3-提现成功, 4-提现失败',
    reject_reason VARCHAR(500) DEFAULT NULL COMMENT '拒绝原因',
    auditor_id BIGINT(20) DEFAULT NULL COMMENT '审核人ID',
    auditor_name VARCHAR(100) DEFAULT NULL COMMENT '审核人姓名',
    audit_time DATETIME DEFAULT NULL COMMENT '审核时间',
    audit_remark VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    transfer_time DATETIME DEFAULT NULL COMMENT '转账时间',
    transfer_remark VARCHAR(500) DEFAULT NULL COMMENT '转账备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_apply_no (apply_no),
    INDEX idx_shop_id (shop_id),
    INDEX idx_apply_status (apply_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现申请';

-- -------------------------------------------------
-- 6.4 店铺资金流水
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_shop_account_flow (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    shop_name VARCHAR(100) DEFAULT NULL COMMENT '店铺名称',
    flow_type VARCHAR(50) NOT NULL COMMENT '流水类型: order_income-订单收入, order_refund-订单退款, withdraw_apply-提现申请, withdraw_success-提现成功, withdraw_fail-提现失败, commission-平台抽成, adjust-调整',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额(正数增加,负数减少)',
    balance DECIMAL(10,2) DEFAULT NULL COMMENT '变动后余额',
    frozen_balance DECIMAL(10,2) DEFAULT NULL COMMENT '变动后冻结金额',
    order_id BIGINT(20) DEFAULT NULL COMMENT '关联订单ID',
    withdraw_id BIGINT(20) DEFAULT NULL COMMENT '关联提现ID',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    operator_id BIGINT(20) DEFAULT NULL COMMENT '操作人ID',
    operator_name VARCHAR(100) DEFAULT NULL COMMENT '操作人姓名',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_flow_type (flow_type),
    INDEX idx_order_id (order_id),
    INDEX idx_withdraw_id (withdraw_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺资金流水';

-- -------------------------------------------------
-- 6.5 店铺结算汇总(按周期)
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_shop_settlement_summary (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    shop_name VARCHAR(100) DEFAULT NULL COMMENT '店铺名称',
    settlement_period VARCHAR(20) NOT NULL COMMENT '结算周期(如: 2024-01)',
    order_count INT(11) DEFAULT 0 COMMENT '订单数',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '订单总金额',
    commission_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '抽成金额',
    refund_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '退款金额',
    settlement_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '结算金额',
    withdraw_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '已提现金额',
    pending_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '待结算金额',
    settlement_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '结算状态: 0-待结算, 1-已结算',
    settlement_time DATETIME DEFAULT NULL COMMENT '结算时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_shop_period (shop_id, settlement_period),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺结算汇总';
