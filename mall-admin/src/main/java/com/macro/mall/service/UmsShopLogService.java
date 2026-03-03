package com.macro.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.github.pagehelper.PageInfo;
import com.macro.mall.model.UmsShopLog;

/**
 * 商户操作日志Service
 * Created by macro on 2026/3/2.
 */
public interface UmsShopLogService extends IService<UmsShopLog> {

    /**
     * 记录操作日志
     */
    void create(UmsShopLog log);

    /**
     * 分页查询店铺日志
     */
    PageInfo<UmsShopLog> list(Long shopId, String operateType, Integer pageNum, Integer pageSize);

    /**
     * 获取操作详情
     */
    UmsShopLog getItem(Long id);
}
