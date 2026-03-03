package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopReviewMapper;
import com.macro.mall.model.UmsShopReview;
import com.macro.mall.service.UmsShopReviewService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

@Service
public class UmsShopReviewServiceImpl extends ServiceImpl<UmsShopReviewMapper, UmsShopReview> implements UmsShopReviewService {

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
        return this.save(review) ? 1 : 0;
    }

    @Override
    public UmsShopReview getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<UmsShopReview> list(Long shopId, Integer score, Integer isShow, Integer pageNum, Integer pageSize) {
        QueryWrapper<UmsShopReview> wrapper = new QueryWrapper<>();
        wrapper.eq("delete_status", 0);
        
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (score != null) {
            wrapper.eq("total_score", score);
        }
        if (isShow != null) {
            wrapper.eq("is_show", isShow);
        }
        
        wrapper.orderByDesc("create_time");
        return reviewMapper.selectList(wrapper);
    }

    @Override
    public int reply(Long id, String replyContent) {
        UmsShopReview review = this.getById(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setReplyContent(replyContent);
        review.setReplyTime(new Date());
        review.setReplyStatus(1);
        review.setUpdateTime(new Date());
        
        return this.updateById(review) ? 1 : 0;
    }

    @Override
    public int updateShowStatus(Long id, Integer isShow) {
        UmsShopReview review = this.getById(id);
        if (review == null) {
            Asserts.fail("评价不存在");
        }
        
        review.setIsShow(isShow);
        review.setUpdateTime(new Date());
        
        return this.updateById(review) ? 1 : 0;
    }
}
