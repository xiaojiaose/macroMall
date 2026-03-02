package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopBannerMapper;
import com.macro.mall.model.UmsShopBannerExample;
import com.macro.mall.model.UmsShopBanner;
import com.macro.mall.service.UmsShopBannerService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 店铺轮播图Service实现
 */
@Service
public class UmsShopBannerServiceImpl implements UmsShopBannerService {

    @Autowired
    private UmsShopBannerMapper bannerMapper;

    @Override
    public int create(UmsShopBanner banner) {
        banner.setShopId(ShopContextHolder.getShopId());
        banner.setCreateTime(new Date());
        banner.setUpdateTime(new Date());
        banner.setStatus(1);
        
        return bannerMapper.insert(banner);
    }

    @Override
    public int update(UmsShopBanner banner) {
        UmsShopBanner dbBanner = bannerMapper.selectByPrimaryKey(banner.getId());
        if (dbBanner == null) {
            Asserts.fail("轮播图不存在");
        }
        
        banner.setUpdateTime(new Date());
        return bannerMapper.updateByPrimaryKey(banner);
    }

    @Override
    public int delete(Long id) {
        UmsShopBanner banner = bannerMapper.selectByPrimaryKey(id);
        if (banner == null) {
            Asserts.fail("轮播图不存在");
        }
        return bannerMapper.deleteByPrimaryKey(id);
    }

    @Override
    public UmsShopBanner getDetail(Long id) {
        return bannerMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<UmsShopBanner> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        UmsShopBannerExample example = new UmsShopBannerExample();
        UmsShopBannerExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (status != null) {
            criteria.andStatusEqualTo(status);
        }
        
        example.setOrderByClause("sort ASC, create_time DESC");
        return bannerMapper.selectByExample(example);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        UmsShopBanner banner = bannerMapper.selectByPrimaryKey(id);
        if (banner == null) {
            Asserts.fail("轮播图不存在");
        }
        
        banner.setStatus(status);
        banner.setUpdateTime(new Date());
        
        return bannerMapper.updateByPrimaryKey(banner);
    }
}
