package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.PmsProductFavoriteMapper;
import com.macro.mall.model.PmsProductFavorite;
import com.macro.mall.service.PmsProductFavoriteService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

import java.util.Date;
import java.util.List;

@Service
public class PmsProductFavoriteServiceImpl extends ServiceImpl<PmsProductFavoriteMapper, PmsProductFavorite> implements PmsProductFavoriteService {

    @Autowired
    private PmsProductFavoriteMapper favoriteMapper;

    @Override
    public int add(Long productId) {
        Long memberId = ShopContextHolder.getMemberId();
        
        QueryWrapper<PmsProductFavorite> checkWrapper = new QueryWrapper<>();
        checkWrapper.eq("member_id", memberId);
        checkWrapper.eq("product_id", productId);
        List<PmsProductFavorite> exist = favoriteMapper.selectList(checkWrapper);
        if (!exist.isEmpty()) {
            Asserts.fail("已收藏该商品");
        }
        
        PmsProductFavorite favorite = new PmsProductFavorite();
        favorite.setMemberId(memberId);
        favorite.setProductId(productId);
        favorite.setShopId(ShopContextHolder.getShopId());
        favorite.setCreateTime(new Date());
        
        return this.save(favorite) ? 1 : 0;
    }

    @Override
    public int cancel(Long productId) {
        Long memberId = ShopContextHolder.getMemberId();
        
        QueryWrapper<PmsProductFavorite> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.eq("product_id", productId);
        
        return this.remove(wrapper) ? 1 : 0;
    }

    @Override
    public boolean checkFavorite(Long productId) {
        Long memberId = ShopContextHolder.getMemberId();
        
        QueryWrapper<PmsProductFavorite> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        wrapper.eq("product_id", productId);
        List<PmsProductFavorite> exist = favoriteMapper.selectList(wrapper);
        
        return !exist.isEmpty();
    }

    @Override
    public List<PmsProductFavorite> list(Long memberId, Integer pageNum, Integer pageSize) {
        QueryWrapper<PmsProductFavorite> wrapper = new QueryWrapper<>();
        if (memberId != null) {
            wrapper.eq("member_id", memberId);
        }
        wrapper.orderByDesc("create_time");
        
        return favoriteMapper.selectList(wrapper);
    }

    @Override
    public int getCount(Long memberId) {
        QueryWrapper<PmsProductFavorite> wrapper = new QueryWrapper<>();
        wrapper.eq("member_id", memberId);
        
        return Math.toIntExact(this.count(wrapper));
    }
}
