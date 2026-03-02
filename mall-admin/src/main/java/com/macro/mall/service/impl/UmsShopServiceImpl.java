package com.macro.mall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.macro.mall.common.exception.Asserts;
import com.macro.mall.common.util.ShopContextHolder;
import com.macro.mall.mapper.UmsShopMapper;
import com.macro.mall.mapper.UmsShopLogMapper;
import com.macro.mall.model.*;
import com.macro.mall.service.UmsShopLogService;
import com.macro.mall.service.UmsShopService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 店铺管理Service实现
 * Created by macro on 2026/3/2.
 */
@Service
public class UmsShopServiceImpl implements UmsShopService {
    
    @Autowired
    private UmsShopMapper shopMapper;
    
    @Autowired
    private UmsShopLogService shopLogService;
    
    @Autowired
    private UmsShopLogMapper shopLogMapper;

    @Override
    public PageInfo<UmsShop> list(Integer status, String shopName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        UmsShopExample example = new UmsShopExample();
        UmsShopExample.Criteria criteria = example.createCriteria();
        
        if (status != null) {
            criteria.andShopStatusEqualTo(status);
        }
        if (StrUtil.isNotEmpty(shopName)) {
            criteria.andShopNameLike("%" + shopName + "%");
        }
        example.setOrderByClause("create_time desc");
        
        List<UmsShop> list = shopMapper.selectByExample(example);
        return new PageInfo<>(list);
    }

    @Override
    public UmsShop getItem(Long id) {
        return shopMapper.selectByPrimaryKey(id);
    }

    @Override
    public UmsShop getMyShop() {
        Long shopId = ShopContextHolder.getShopId();
        if (shopId == null) {
            return null;
        }
        return shopMapper.selectByPrimaryKey(shopId);
    }

    @Override
    @Transactional
    public void update(UmsShop shop) {
        UmsShop dbShop = shopMapper.selectByPrimaryKey(shop.getId());
        if (dbShop == null) {
            Asserts.fail("店铺不存在");
        }
        
        shop.setUpdateTime(new Date());
        shopMapper.updateByPrimaryKey(shop);
    }

    @Override
    @Transactional
    public void freeze(Long id, String reason) {
        UmsShop shop = shopMapper.selectByPrimaryKey(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        if (shop.getShopStatus() != 1) {
            Asserts.fail("只有营业中的店铺才能冻结");
        }
        
        shop.setShopStatus(2); // 冻结
        shop.setUpdateTime(new Date());
        shopMapper.updateByPrimaryKey(shop);
        
        // 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(shop.getId());
        log.setShopName(shop.getShopName());
        log.setOperateType("freeze");
        log.setOperateStatus(1);
        log.setOperateDetail("冻结店铺: " + reason);
        log.setCreateTime(new Date());
        shopLogService.create(log);
    }

    @Override
    @Transactional
    public void unfreeze(Long id, String remark) {
        UmsShop shop = shopMapper.selectByPrimaryKey(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        if (shop.getShopStatus() != 2) {
            Asserts.fail("只有冻结的店铺才能解冻");
        }
        
        shop.setShopStatus(1); // 营业
        shop.setUpdateTime(new Date());
        shopMapper.updateByPrimaryKey(shop);
        
        // 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(shop.getId());
        log.setShopName(shop.getShopName());
        log.setOperateType("unfreeze");
        log.setOperateStatus(1);
        log.setOperateDetail("解冻店铺" + (StrUtil.isNotEmpty(remark) ? ": " + remark : ""));
        log.setCreateTime(new Date());
        shopLogService.create(log);
    }

    @Override
    @Transactional
    public void close(Long id, String reason) {
        UmsShop shop = shopMapper.selectByPrimaryKey(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        
        shop.setShopStatus(0); // 关闭
        shop.setCloseTime(new Date());
        shop.setUpdateTime(new Date());
        shopMapper.updateByPrimaryKey(shop);
        
        // 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(shop.getId());
        log.setShopName(shop.getShopName());
        log.setOperateType("close");
        log.setOperateStatus(1);
        log.setOperateDetail("关闭店铺: " + reason);
        log.setCreateTime(new Date());
        shopLogService.create(log);
    }

    @Override
    @Transactional
    public void reopen(Long id, String remark) {
        UmsShop shop = shopMapper.selectByPrimaryKey(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        if (shop.getShopStatus() != 0) {
            Asserts.fail("只有关闭的店铺才能重开");
        }
        
        shop.setShopStatus(1); // 营业
        shop.setCloseTime(null);
        shop.setUpdateTime(new Date());
        shopMapper.updateByPrimaryKey(shop);
        
        // 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(shop.getId());
        log.setShopName(shop.getShopName());
        log.setOperateType("reopen");
        log.setOperateStatus(1);
        log.setOperateDetail("重开店铺" + (StrUtil.isNotEmpty(remark) ? ": " + remark : ""));
        log.setCreateTime(new Date());
        shopLogService.create(log);
    }

    @Override
    public UmsShop getByShopCode(String shopCode) {
        UmsShopExample example = new UmsShopExample();
        example.createCriteria().andShopCodeEqualTo(shopCode);
        List<UmsShop> list = shopMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }
}
