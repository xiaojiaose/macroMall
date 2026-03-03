package com.macro.mall.service;

import com.macro.mall.model.UmsShopReview;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 店铺评价Service
 */
public interface UmsShopReviewService extends IService<UmsShopReview> {

    /**
     * 创建店铺评价
     */
    int create(UmsShopReview review);

    /**
     * 获取评价详情
     */
    UmsShopReview getDetail(Long id);

    /**
     * 分页查询店铺评价
     */
    List<UmsShopReview> list(Long shopId, Integer score, Integer isShow, Integer pageNum, Integer pageSize);

    /**
     * 商家回复评价
     */
    int reply(Long id, String replyContent);

    /**
     * 显示/隐藏评价
     */
    int updateShowStatus(Long id, Integer isShow);
}
