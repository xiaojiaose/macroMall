-- ===============================================
-- B2B2C Phase 7: 店铺门面+搜索+收藏
-- ===============================================

-- -------------------------------------------------
-- 7.1 店铺装修
-- -------------------------------------------------
-- 店铺首页配置
CREATE TABLE IF NOT EXISTS ums_shop_home_config (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    config_type VARCHAR(50) NOT NULL COMMENT '配置类型: banner-轮播图, notice-公告, nav-导航, floor-楼层',
    config_content TEXT COMMENT '配置内容(JSON)',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_config_type (config_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺首页配置';

-- 店铺轮播图
CREATE TABLE IF NOT EXISTS ums_shop_banner (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    title VARCHAR(100) DEFAULT NULL COMMENT '标题',
    pic_url VARCHAR(500) NOT NULL COMMENT '图片URL',
    link_url VARCHAR(500) DEFAULT NULL COMMENT '跳转链接',
    link_type TINYINT(1) DEFAULT 0 COMMENT '链接类型: 0-无, 1-商品, 2-分类, 3-活动, 4-外部链接',
    link_id BIGINT(20) DEFAULT NULL COMMENT '关联ID',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺轮播图';

-- -------------------------------------------------
-- 7.2 商品收藏
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS pms_product_favorite (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    product_id BIGINT(20) NOT NULL COMMENT '商品ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_member_product (member_id, product_id),
    INDEX idx_member_id (member_id),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品收藏';

-- 店铺收藏
CREATE TABLE IF NOT EXISTS ums_shop_favorite (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_member_shop (member_id, shop_id),
    INDEX idx_member_id (member_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺收藏';

-- -------------------------------------------------
-- 7.3 浏览历史
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_member_browse_history (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    member_id BIGINT(20) NOT NULL COMMENT '会员ID',
    product_id BIGINT(20) NOT NULL COMMENT '商品ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    browse_time DATETIME DEFAULT NULL COMMENT '浏览时间',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_member_id (member_id),
    INDEX idx_shop_id (shop_id),
    INDEX idx_browse_time (browse_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='浏览历史';

-- -------------------------------------------------
-- 7.4 搜索相关
-- -------------------------------------------------
-- 店铺搜索关键词
CREATE TABLE IF NOT EXISTS ums_shop_search_keyword (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    keyword VARCHAR(100) NOT NULL COMMENT '关键词',
    search_count INT(11) DEFAULT 0 COMMENT '搜索次数',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_shop_keyword (shop_id, keyword),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺搜索关键词';

-- 热门搜索
CREATE TABLE IF NOT EXISTS ums_shop_hot_keyword (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) DEFAULT NULL COMMENT '店铺ID(NULL为平台)',
    keyword VARCHAR(100) NOT NULL COMMENT '关键词',
    keyword_type TINYINT(1) NOT NULL DEFAULT 0 COMMENT '类型: 0-平台, 1-店铺',
    click_count INT(11) DEFAULT 0 COMMENT '点击次数',
    sort INT(11) DEFAULT 0 COMMENT '排序',
    status TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT NULL COMMENT '创建时间',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='热门搜索';

-- -------------------------------------------------
-- 7.5 店铺评价统计
-- -------------------------------------------------
CREATE TABLE IF NOT EXISTS ums_shop_review_stats (
    id BIGINT(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    shop_id BIGINT(20) NOT NULL COMMENT '店铺ID',
    total_count INT(11) DEFAULT 0 COMMENT '评价总数',
    good_count INT(11) DEFAULT 0 COMMENT '好评数',
    middle_count INT(11) DEFAULT 0 COMMENT '中评数',
    bad_count INT(11) DEFAULT 0 COMMENT '差评数',
    total_score DECIMAL(3,2) DEFAULT 5.00 COMMENT '总评分',
    description_score DECIMAL(3,2) DEFAULT 5.00 COMMENT '描述评分',
    service_score DECIMAL(3,2) DEFAULT 5.00 COMMENT '服务评分',
    logistics_score DECIMAL(3,2) DEFAULT 5.00 COMMENT '物流评分',
    update_time DATETIME DEFAULT NULL COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_shop_id (shop_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺评价统计';
