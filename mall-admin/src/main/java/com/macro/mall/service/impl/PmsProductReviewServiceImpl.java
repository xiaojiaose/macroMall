package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.PmsProductReviewMapper;
import com.macro.mall.model.PmsProductReview;
import com.macro.mall.service.PmsProductReviewService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

/**
 * 商品评价Service实现
 */
@Service
public class PmsProductReviewServiceImpl extends ServiceImpl<PmsProductReviewMapper, PmsProductReview> implements PmsProductReviewService {

    @Autowired
    private PmsProductReviewMapper reviewMapper;

    @Override
    public int create(PmsProductReview review) {
        review.setShopId(ShopContextHolder.getShopId());
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());
        review.setDeleteStatus(0);
        review.setIsShow(1);
        review.setReplyStatus(0);
        return this.save(review) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        PmsProductReview review = this.getById(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        return this.removeById(id) ? 1 : 0;
    }

    @Override
    public PmsProductReview getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<PmsProductReview> list(Long productId, Integer starScore, Integer isShow, Integer pageNum, Integer pageSize) {
        QueryWrapper<PmsProductReview> wrapper = new QueryWrapper<>();
        wrapper.eq("delete_status", 0);
        
        if (productId != null) {
            wrapper.eq("product_id", productId);
        }
        if (starScore != null) {
            wrapper.eq("star_score", starScore);
        }
        if (isShow != null) {
            wrapper.eq("is_show", isShow);
        }
        
        wrapper.orderByDesc("create_time");
        return reviewMapper.selectList(wrapper);
    }

    @Override
    public int reply(Long id, String replyContent) {
        PmsProductReview review = this.getById(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setReplyContent(replyContent);
        review.setReplyTime(new Date());
        review.setReplyStatus(1);
        review.setShopIdReply(ShopContextHolder.getShopId());
        review.setUpdateTime(new Date());
        
        return this.updateById(review) ? 1 : 0;
    }

    @Override
    public int updateShowStatus(Long id, Integer isShow) {
        PmsProductReview review = this.getById(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setIsShow(isShow);
        review.setUpdateTime(new Date());
        
        return this.updateById(review) ? 1 : 0;
    }

    @Override
    public int deleteReview(Long id) {
        PmsProductReview review = this.getById(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setDeleteStatus(1);
        review.setUpdateTime(new Date());
        
        return this.updateById(review) ? 1 : 0;
    }
}
