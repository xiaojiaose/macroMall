-- ===============================================
-- B2B2C Phase 8: 消息通知
-- ===============================================

-- -------------------------------------------------
-- 8.1 消息模板
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_message_template (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    code VARCHAR(50) NOT NULL COMMENT '模板编码',
    name VARCHAR(100) NOT NULL COMMENT '模板名称',
    title VARCHAR(200) DEFAULT NULL COMMENT '标题模板',
    content TEXT NOT NULL COMMENT '内容模板',
    type TINYINT(1) NOT NULL DEFAULT 1 COMMENT '类型: 1-系统消息, 2-短信, 3-邮件, 4-微信模板消息',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    remark VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息模板';

-- -------------------------------------------------
-- 8.2 消息记录
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_message (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT(20) DEFAULT NULL COMMENT '接收会员ID(系统消息)',
    shop_id BIGINT(20) DEFAULT NULL COMMENT '接收店铺ID(商户消息)',
    template_id BIGINT(20) DEFAULT NULL COMMENT '消息模板ID',
    message_type VARCHAR(50) DEFAULT NULL COMMENT '消息类型',
    title VARCHAR(200) DEFAULT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    send_type TINYINT(1) NOT NULL DEFAULT 1 COMMENT '发送方式: 1-系统消息, 2-短信, 3-邮件, 4-微信',
    send_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '发送状态: 0-待发送, 1-已发送, 2-发送失败',
    send_time DATETIME DEFAULT NULL COMMENT '发送时间',
    read_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '阅读状态: 0-未读, 1-已读',
    read_time DATETIME DEFAULT NULL COMMENT '阅读时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_member_id (member_id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_send_status (send_status),
    INDEX idx_read_status (read_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息记录';

-- -------------------------------------------------
-- 8.3 站内信(会员)
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_member_message (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    message_type VARCHAR(50) NOT NULL COMMENT '消息类型: order-订单, refund-售后, coupon-优惠, system-系统',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    message_link VARCHAR(500) DEFAULT NULL COMMENT '消息链接',
    link_id BIGINT(20) DEFAULT NULL COMMENT '关联ID',
    is_read TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读: 0-否, 1-是',
    read_time DATETIME DEFAULT NULL COMMENT '阅读时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_member_id (member_id),
    INDEX idx_message_type (message_type),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员站内信';

-- -------------------------------------------------
-- 8.4 商户通知
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_shop_message (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    message_type VARCHAR(50) NOT NULL COMMENT '消息类型: order-新订单, refund-售后, settlement-结算, system-系统',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    message_link VARCHAR(500) DEFAULT NULL COMMENT '消息链接',
    link_id BIGINT(20) DEFAULT NULL COMMENT '关联ID',
    is_read TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读: 0-否, 1-是',
    read_time DATETIME DEFAULT NULL COMMENT '阅读时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_message_type (message_type),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商户通知';

-- -------------------------------------------------
-- 8.5 短信发送记录
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_sms_send_record (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    phone VARCHAR(20) NOT NULL COMMENT '手机号',
    template_code VARCHAR(50) DEFAULT NULL COMMENT '模板编码',
    template_params VARCHAR(500) DEFAULT NULL COMMENT '模板参数(JSON)',
    content VARCHAR(500) NOT NULL COMMENT '短信内容',
    send_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '发送状态: 0-待发送, 1-成功, 2-失败',
    send_time DATETIME DEFAULT NULL COMMENT '发送时间',
    error_code VARCHAR(50) DEFAULT NULL COMMENT '错误码',
    error_msg VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_phone (phone),
    INDEX idx_send_status (send_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信发送记录';

-- -------------------------------------------------
-- 8.6 邮件发送记录
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_email_send_record (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    to_email VARCHAR(100) NOT NULL COMMENT '收件人邮箱',
    cc_email VARCHAR(500) DEFAULT NULL COMMENT '抄送邮箱',
    subject VARCHAR(200) NOT NULL COMMENT '邮件主题',
    content TEXT COMMENT '邮件内容',
    send_status TINYINT(1) NOT NULL DEFAULT 0 COMMENT '发送状态: 0-待发送, 1-成功, 2-失败',
    send_time DATETIME DEFAULT NULL COMMENT '发送时间',
    error_msg VARCHAR(500) DEFAULT NULL COMMENT '错误信息',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_to_email (to_email),
    INDEX idx_send_status (send_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件发送记录';
