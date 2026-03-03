package com.macro.mall.service;

import com.macro.mall.model.PmsProductReview;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 商品评价Service
 */
public interface PmsProductReviewService extends IService<PmsProductReview> {

    /**
     * 创建评价
     */
    int create(PmsProductReview review);

    /**
     * 删除评价
     */
    int delete(Long id);

    /**
     * 获取评价详情
     */
    PmsProductReview getDetail(Long id);

    /**
     * 分页查询评价
     */
    List<PmsProductReview> list(Long productId, Integer starScore, Integer isShow, Integer pageNum, Integer pageSize);

    /**
     * 商家回复评价
     */
    int reply(Long id, String replyContent);

    /**
     * 显示/隐藏评价
     */
    int updateShowStatus(Long id, Integer isShow);

    /**
     * 删除评价(软删除)
     */
    int deleteReview(Long id);
}
