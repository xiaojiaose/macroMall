package com.macro.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.github.pagehelper.PageInfo;
import com.macro.mall.model.UmsShop;

/**
 * 店铺管理Service
 * Created by macro on 2026/3/2.
 */
public interface UmsShopService extends IService<UmsShop> {

    /**
     * 分页查询店铺列表
     */
    PageInfo<UmsShop> list(Integer status, String shopName, Integer pageNum, Integer pageSize);

    /**
     * 获取店铺详情
     */
    UmsShop getItem(Long id);

    /**
     * 获取当前登录商户的店铺信息
     */
    UmsShop getMyShop();

    /**
     * 更新店铺信息
     */
    void update(UmsShop shop);

    /**
     * 冻结店铺
     */
    void freeze(Long id, String reason);

    /**
     * 解冻店铺
     */
    void unfreeze(Long id, String remark);

    /**
     * 关闭店铺
     */
    void close(Long id, String reason);

    /**
     * 重开店铺
     */
    void reopen(Long id, String remark);

    /**
     * 根据店铺编码查询
     */
    UmsShop getByShopCode(String shopCode);
}
