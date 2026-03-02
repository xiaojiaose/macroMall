package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.PmsProductFavoriteMapper;
import com.macro.mall.model.PmsProductFavoriteExample;
import com.macro.mall.model.PmsProductFavorite;
import com.macro.mall.service.PmsProductFavoriteService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 商品收藏Service实现
 */
@Service
public class PmsProductFavoriteServiceImpl implements PmsProductFavoriteService {

    @Autowired
    private PmsProductFavoriteMapper favoriteMapper;

    @Override
    public int add(Long productId) {
        Long memberId = ShopContextHolder.getMemberId();
        
        // 检查是否已收藏
        PmsProductFavoriteExample example = new PmsProductFavoriteExample();
        example.createCriteria().andMemberIdEqualTo(memberId).andProductIdEqualTo(productId);
        List<PmsProductFavorite> exist = favoriteMapper.selectByExample(example);
        if (!exist.isEmpty()) {
            Asserts.fail("已收藏该商品");
        }
        
        PmsProductFavorite favorite = new PmsProductFavorite();
        favorite.setMemberId(memberId);
        favorite.setProductId(productId);
        favorite.setShopId(ShopContextHolder.getShopId());
        favorite.setCreateTime(new Date());
        
        return favoriteMapper.insert(favorite);
    }

    @Override
    public int cancel(Long productId) {
        Long memberId = ShopContextHolder.getMemberId();
        
        PmsProductFavoriteExample example = new PmsProductFavoriteExample();
        example.createCriteria().andMemberIdEqualTo(memberId).andProductIdEqualTo(productId);
        
        return favoriteMapper.deleteByExample(example);
    }

    @Override
    public boolean checkFavorite(Long productId) {
        Long memberId = ShopContextHolder.getMemberId();
        
        PmsProductFavoriteExample example = new PmsProductFavoriteExample();
        example.createCriteria().andMemberIdEqualTo(memberId).andProductIdEqualTo(productId);
        List<PmsProductFavorite> exist = favoriteMapper.selectByExample(example);
        
        return !exist.isEmpty();
    }

    @Override
    public List<PmsProductFavorite> list(Long memberId, Integer pageNum, Integer pageSize) {
        PmsProductFavoriteExample example = new PmsProductFavoriteExample();
        if (memberId != null) {
            example.createCriteria().andMemberIdEqualTo(memberId);
        }
        example.setOrderByClause("create_time DESC");
        
        return favoriteMapper.selectByExample(example);
    }

    @Override
    public int getCount(Long memberId) {
        PmsProductFavoriteExample example = new PmsProductFavoriteExample();
        example.createCriteria().andMemberIdEqualTo(memberId);
        
        return (int) favoriteMapper.countByExample(example);
    }
}
