package com.macro.mall.service;

import com.macro.mall.model.PmsProductFavorite;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 商品收藏Service
 */
public interface PmsProductFavoriteService extends IService<PmsProductFavorite> {

    /**
     * 添加收藏
     */
    int add(Long productId);

    /**
     * 取消收藏
     */
    int cancel(Long productId);

    /**
     * 检查是否收藏
     */
    boolean checkFavorite(Long productId);

    /**
     * 获取收藏列表
     */
    List<PmsProductFavorite> list(Long memberId, Integer pageNum, Integer pageSize);

    /**
     * 获取收藏数量
     */
    int getCount(Long memberId);
}
