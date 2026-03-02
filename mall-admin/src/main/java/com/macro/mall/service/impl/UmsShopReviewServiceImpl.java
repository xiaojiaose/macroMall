package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopReviewMapper;
import com.macro.mall.model.UmsShopReviewExample;
import com.macro.mall.model.UmsShopReview;
import com.macro.mall.service.UmsShopReviewService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 店铺评价Service实现
 */
@Service
public class UmsShopReviewServiceImpl implements UmsShopReviewService {

    @Autowired
    private UmsShopReviewMapper reviewMapper;

    @Override
    public int create(UmsShopReview review) {
        review.setShopId(ShopContextHolder.getShopId());
        review.setCreateTime(new Date());
        review.setUpdateTime(new Date());
        review.setDeleteStatus(0);
        review.setIsShow(1);
        review.setReplyStatus(0);
        return reviewMapper.insert(review);
    }

    @Override
    public UmsShopReview getDetail(Long id) {
        return reviewMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<UmsShopReview> list(Long shopId, Integer score, Integer isShow, Integer pageNum, Integer pageSize) {
        UmsShopReviewExample example = new UmsShopReviewExample();
        UmsShopReviewExample.Criteria criteria = example.createCriteria();
        criteria.andDeleteStatusEqualTo(0);
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (score != null) {
            criteria.andTotalScoreEqualTo(score);
        }
        if (isShow != null) {
            criteria.andIsShowEqualTo(isShow);
        }
        
        example.setOrderByClause("create_time DESC");
        return reviewMapper.selectByExample(example);
    }

    @Override
    public int reply(Long id, String replyContent) {
        UmsShopReview review = reviewMapper.selectByPrimaryKey(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setReplyContent(replyContent);
        review.setReplyTime(new Date());
        review.setReplyStatus(1);
        review.setUpdateTime(new Date());
        
        return reviewMapper.updateByPrimaryKey(review);
    }

    @Override
    public int updateShowStatus(Long id, Integer isShow) {
        UmsShopReview review = reviewMapper.selectByPrimaryKey(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setIsShow(isShow);
        review.setUpdateTime(new Date());
        
        return reviewMapper.updateByPrimaryKey(review);
    }
}
