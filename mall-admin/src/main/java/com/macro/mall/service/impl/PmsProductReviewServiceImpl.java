package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.PmsProductReviewMapper;
import com.macro.mall.model.PmsProductReviewExample;
import com.macro.mall.model.PmsProductReview;
import com.macro.mall.service.PmsProductReviewService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 商品评价Service实现
 */
@Service
public class PmsProductReviewServiceImpl implements PmsProductReviewService {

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
        return reviewMapper.insert(review);
    }

    @Override
    public int delete(Long id) {
        PmsProductReview review = reviewMapper.selectByPrimaryKey(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        return reviewMapper.deleteByPrimaryKey(id);
    }

    @Override
    public PmsProductReview getDetail(Long id) {
        return reviewMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<PmsProductReview> list(Long productId, Integer starScore, Integer isShow, Integer pageNum, Integer pageSize) {
        PmsProductReviewExample example = new PmsProductReviewExample();
        PmsProductReviewExample.Criteria criteria = example.createCriteria();
        criteria.andDeleteStatusEqualTo(0);
        
        if (productId != null) {
            criteria.andProductIdEqualTo(productId);
        }
        if (starScore != null) {
            criteria.andStarScoreEqualTo(starScore);
        }
        if (isShow != null) {
            criteria.andIsShowEqualTo(isShow);
        }
        
        example.setOrderByClause("create_time DESC");
        return reviewMapper.selectByExample(example);
    }

    @Override
    public int reply(Long id, String replyContent) {
        PmsProductReview review = reviewMapper.selectByPrimaryKey(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setReplyContent(replyContent);
        review.setReplyTime(new Date());
        review.setReplyStatus(1);
        review.setShopIdReply(ShopContextHolder.getShopId());
        review.setUpdateTime(new Date());
        
        return reviewMapper.updateByPrimaryKey(review);
    }

    @Override
    public int updateShowStatus(Long id, Integer isShow) {
        PmsProductReview review = reviewMapper.selectByPrimaryKey(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setIsShow(isShow);
        review.setUpdateTime(new Date());
        
        return reviewMapper.updateByPrimaryKey(review);
    }

    @Override
    public int deleteReview(Long id) {
        PmsProductReview review = reviewMapper.selectByPrimaryKey(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setDeleteStatus(1);
        review.setUpdateTime(new Date());
        
        return reviewMapper.updateByPrimaryKey(review);
    }
}
