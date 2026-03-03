package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopBannerMapper;
import com.macro.mall.model.UmsShopBannerExample;
import com.macro.mall.model.UmsShopBanner;
import com.macro.mall.service.UmsShopBannerService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

/**
 * 店铺轮播图Service实现
 */
@Service
public class UmsShopBannerServiceImpl extends ServiceImpl<UmsShopBannerMapper, UmsShopBanner> implements UmsShopBannerService {

    @Autowired
    private UmsShopBannerMapper bannerMapper;

    

    @Override
    public int create(UmsShopBanner banner) {
        banner.setShopId(ShopContextHolder.getShopId());
        banner.setCreateTime(new Date());
        banner.setUpdateTime(new Date());
        banner.setStatus(1);
        
        return this.save(banner) ? 1 : 0;
    }

    @Override
    public int update(UmsShopBanner banner) {
        UmsShopBanner dbBanner = this.getById(banner.getId());
        if (dbBanner == null) {
            Asserts.fail("轮播图不存在");
        }
        
        banner.setUpdateTime(new Date());
        return this.updateById(banner) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        UmsShopBanner banner = this.getById(id);
        if (banner == null) {
            Asserts.fail("轮播图不存在");
        }
        return this.removeById(id) ? 1 : 0;
    }

    @Override
    public UmsShopBanner getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<UmsShopBanner> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        // Build dynamic query with MyBatis-Plus wrapper
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UmsShopBanner> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByAsc("sort").orderByDesc("create_time");
        return bannerMapper.selectList(wrapper);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        UmsShopBanner banner = this.getById(id);
        if (banner == null) {
            Asserts.fail("轮播图不存在");
        }
        
        banner.setStatus(status);
        banner.setUpdateTime(new Date());
        
        return this.updateById(banner) ? 1 : 0;
    }
}
