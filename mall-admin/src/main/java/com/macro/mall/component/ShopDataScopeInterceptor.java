package com.macro.mall.component;

import com.macro.mall.common.util.ShopContextHolder;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.MetaObject;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Plugin;
import org.apache.ibatis.plugin.Signature;
import java.util.Properties;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MyBatis数据隔离拦截器
 * 自动为商户用户的查询添加shop_id过滤条件
 * 
 * 支持的表和字段映射:
 * - pms_product: shop_id
 * - pms_product_category: shop_id
 * - oms_order: shop_id
 * - oms_order_item: shop_id
 * - 等等...
 * 
 * 使用方式:
 * 1. 在需要数据隔离的表添加shop_id字段
 * 2. 配置本拦截器(已自动配置)
 * 3. 商户用户登录后,系统自动过滤只属于该商户的数据
 * 
 * Created by macro on 2026/3/2.
 */
@Intercepts({
    @Signature(type = StatementHandler.class, method = "prepare", args = {Connection.class, Integer.class})
})
public class ShopDataScopeInterceptor implements Interceptor {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(ShopDataScopeInterceptor.class);
    
    // 需要进行数据隔离的表及其shop_id字段名
    private static final Map<String, String> SHOP_ID_MAPPINGS = new HashMap<>();
    static {
        // 商品相关
        SHOP_ID_MAPPINGS.put("pms_product", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_product_category", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_brand", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_product_attribute", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_product_attribute_value", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_sku_stock", "shop_id");
        // 订单相关
        SHOP_ID_MAPPINGS.put("oms_order", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_item", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_split", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_item_split", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_delivery", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_return_apply", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_return_reason", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_return_log", "shop_id");
        // 购物车
        SHOP_ID_MAPPINGS.put("oms_cart_item", "shop_id");
        // 运费模板
        SHOP_ID_MAPPINGS.put("oms_shipping_template", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_shipping_template_region", "shop_id");
        // 营销相关
        SHOP_ID_MAPPINGS.put("sms_coupon", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_coupon_product_relation", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_coupon_use_record", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_flash_promotion", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_flash_promotion_session", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_flash_promotion_product", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_group_activity", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_group_record", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_full_reduce", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_home_recommend_product", "shop_id");
        SHOP_ID_MAPPINGS.put("sms_home_recommend_subject", "shop_id");
        // 评价相关
        SHOP_ID_MAPPINGS.put("pms_product_review", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_review", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_product_review_like", "shop_id");
        // 结算相关
        SHOP_ID_MAPPINGS.put("ums_shop_settlement_account", "shop_id");
        SHOP_ID_MAPPINGS.put("oms_order_settlement", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_withdraw_apply", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_account_flow", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_settlement_summary", "shop_id");
        // 店铺门面+收藏+搜索
        SHOP_ID_MAPPINGS.put("ums_shop_home_config", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_banner", "shop_id");
        SHOP_ID_MAPPINGS.put("pms_product_favorite", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_favorite", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_member_browse_history", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_search_keyword", "shop_id");
        SHOP_ID_MAPPINGS.put("ums_shop_review_stats", "shop_id");
        // 消息通知
        SHOP_ID_MAPPINGS.put("ums_shop_message", "shop_id");
    }
    
    // 忽略检查的SQL关键词(用于平台管理表)
    private static final String[] IGNORE_KEYWORDS = {
        "ums_admin", "ums_role", "ums_menu", "ums_resource",
        "ums_admin_role_relation", "ums_role_menu_relation",
        "ums_admin_permission_relation", "ums_role_permission_relation",
        "ums_shop", "ums_merchant_apply", "ums_shop_log"
    };
    
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        StatementHandler statementHandler = (StatementHandler) invocation.getTarget();
        MetaObject metaObject = SystemMetaObject.forObject(statementHandler);
        
        // 获取SQL类型
        BoundSql boundSql = statementHandler.getBoundSql();
        String sql = boundSql.getSql().trim().toLowerCase();
        
        // 只处理SELECT查询
        if (!sql.startsWith("select")) {
            return invocation.proceed();
        }
        
        // 获取当前商户ID
        Long shopId = ShopContextHolder.getShopId();
        
        // 平台用户(shopId为null)不过滤
        if (shopId == null) {
            return invocation.proceed();
        }
        
        // 检查是否是需要忽略的表
        if (shouldIgnore(sql)) {
            return invocation.proceed();
        }
        
        // 检查SQL是否已包含shop_id过滤条件
        if (sql.contains("shop_id")) {
            return invocation.proceed();
        }
        
        // 查找匹配的表并添加过滤条件
        for (Map.Entry<String, String> entry : SHOP_ID_MAPPINGS.entrySet()) {
            String tableName = entry.getKey();
            String shopIdColumn = entry.getValue();
            
            if (sql.contains(tableName)) {
                LOGGER.debug("Adding shop_id filter for table: {}, shopId: {}", tableName, shopId);
                
                // 修改SQL添加过滤条件
                String modifiedSql = addShopIdFilter(sql, tableName, shopIdColumn, shopId);
                
                // 使用反射修改SQL
                Field sqlField = BoundSql.class.getDeclaredField("sql");
                sqlField.setAccessible(true);
                sqlField.set(boundSql, modifiedSql);
                
                // 同时修改metaObject中的sql
                try {
                    Field originalSqlField = metaObject.getOriginalObject().getClass().getDeclaredField("sql");
                    originalSqlField.setAccessible(true);
                    originalSqlField.set(statementHandler, modifiedSql);
                } catch (NoSuchFieldException e) {
                    // metaObject可能是代理对象,忽略
                }
                
                break;
            }
        }
        
        return invocation.proceed();
    }
    
    /**
     * 添加shop_id过滤条件
     */
    private String addShopIdFilter(String sql, String tableName, String shopIdColumn, Long shopId) {
        // 处理不同的SQL形式
        
        // 1. SELECT ... FROM table_name WHERE ...
        Pattern wherePattern = Pattern.compile("(from\\s+" + tableName + "\\s+where\\s+)", Pattern.CASE_INSENSITIVE);
        Matcher whereMatcher = wherePattern.matcher(sql);
        if (whereMatcher.find()) {
            return sql.substring(0, whereMatcher.end()) 
                + " " + shopIdColumn + " = " + shopId + " AND "
                + sql.substring(whereMatcher.end());
        }
        
        // 2. SELECT ... FROM table_name JOIN ...
        Pattern joinPattern = Pattern.compile("(from\\s+" + tableName + "\\s+)", Pattern.CASE_INSENSITIVE);
        Matcher joinMatcher = joinPattern.matcher(sql);
        if (joinMatcher.find()) {
            int insertPos = joinMatcher.end();
            return sql.substring(0, insertPos) 
                + " WHERE " + shopIdColumn + " = " + shopId + " "
                + sql.substring(insertPos);
        }
        
        // 3. SELECT ... FROM table_name (没有WHERE和JOIN)
        Pattern simplePattern = Pattern.compile("(from\\s+" + tableName + "\\s*$)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE);
        Matcher simpleMatcher = simplePattern.matcher(sql);
        if (simpleMatcher.find()) {
            return sql + " WHERE " + shopIdColumn + " = " + shopId;
        }
        
        return sql;
    }
    
    /**
     * 检查是否应该忽略该表
     */
    private boolean shouldIgnore(String sql) {
        for (String keyword : IGNORE_KEYWORDS) {
            if (sql.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public Object plugin(Object target) {
        if (target instanceof StatementHandler) {
            return Plugin.wrap(target, this);
        }
        return target;
    }
    
    @Override
    public void setProperties(Properties properties) {
        // 可以通过配置文件设置需要过滤的表
    }
}
