package com.macro.mall.common.util;

import cn.hutool.core.util.StrUtil;

/**
 * 商户上下文Holder
 * 用于在当前线程中存储和获取商户ID
 * 
 * ShopContextHolder用于在当前请求线程中存储商户ID
 * 商户用户登录后,ShopContextHolder会存储对应店铺ID
 * 平台用户shopId为null
 * 
 * Created by macro on 2026/3/2.
 */
public class ShopContextHolder {
    
    private static final ThreadLocal<Long> SHOP_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> SHOP_CODE = new ThreadLocal<>();
    private static final ThreadLocal<String> SHOP_NAME = new ThreadLocal<>();
    private static final ThreadLocal<Long> MEMBER_ID = new ThreadLocal<>();
    /**
     * 设置当前线程的商户ID
     */
    public static void setShopId(Long shopId) {
        SHOP_ID.set(shopId);
    }
    
    /**
     * 获取当前线程的商户ID
     * @return 商户ID,平台用户返回null
     */
    public static Long getShopId() {
        return SHOP_ID.get();
    }
    
    /**
     * 设置当前线程的商户编码
     */
    public static void setShopCode(String shopCode) {
        SHOP_CODE.set(shopCode);
    }
    
    /**
     * 获取当前线程的商户编码
     */
    public static String getShopCode() {
        return SHOP_CODE.get();
    }
    
    /**
     * 设置当前线程的商户名称
     */
    public static void setShopName(String shopName) {
        SHOP_NAME.set(shopName);
    }
    
    /**
     * 获取当前线程的商户名称
     */
    public static String getShopName() {
        return SHOP_NAME.get();
    }
    
    /**
     * 设置当前线程的会员ID
     */
    public static void setMemberId(Long memberId) {
        MEMBER_ID.set(memberId);
    }
    
    /**
     * 获取当前线程的会员ID
     */
    public static Long getMemberId() {
        return MEMBER_ID.get();
    }
    
    /**
     * 判断当前用户是否为商户用户
     * @return true-商户用户, false-平台用户
     */
    public static boolean isMerchant() {
        return getShopId() != null;
    }
    
    /**
     * 判断当前用户是否可以看到所有商户数据(平台用户)
     * @return true-平台用户,false-商户用户
     */
    public static boolean isPlatform() {
        return getShopId() == null;
    }
    
    /**
     * 清除当前线程的所有上下文数据
     * 必须在请求结束时调用此方法清理ThreadLocal,防止内存泄漏
     */
    public static void clear() {
        SHOP_ID.remove();
        SHOP_CODE.remove();
        SHOP_NAME.remove();
        MEMBER_ID.remove();
    }
}
