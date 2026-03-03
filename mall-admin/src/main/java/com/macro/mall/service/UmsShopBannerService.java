package com.macro.mall.service;

import com.macro.mall.model.UmsShopBanner;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 店铺轮播图Service
 */
public interface UmsShopBannerService extends IService<UmsShopBanner> {

    /**
     * 创建轮播图
     */
    int create(UmsShopBanner banner);

    /**
     * 更新轮播图
     */
    int update(UmsShopBanner banner);

    /**
     * 删除轮播图
     */
    int delete(Long id);

    /**
     * 获取轮播图详情
     */
    UmsShopBanner getDetail(Long id);

    /**
     * 分页查询轮播图列表
     */
    List<UmsShopBanner> list(Long shopId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 更新轮播图状态
     */
    int updateStatus(Long id, Integer status);
}
