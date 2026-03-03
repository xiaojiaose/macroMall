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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 店铺管理Service实现
 * Created by macro on 2026/3/2.
 */
@Service
public class UmsShopServiceImpl extends ServiceImpl<UmsShopMapper, UmsShop> implements UmsShopService {
    
    
    
    @Autowired
    private UmsShopLogService shopLogService;

    @Autowired
    private UmsShopLogMapper shopLogMapper;

    @Autowired
    private UmsShopMapper shopMapper;

    @Override
    public PageInfo<UmsShop> list(Integer status, String shopName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        
        // Build dynamic query using MyBatis-Plus wrapper
        QueryWrapper<UmsShop> wrapper = new QueryWrapper<>();
        if (status != null) {
            wrapper.eq("shop_status", status);
        }
        if (StrUtil.isNotEmpty(shopName)) {
            wrapper.like("shop_name", shopName);
        }
        wrapper.orderByDesc("create_time");
        
        List<UmsShop> list = this.baseMapper.selectList(wrapper);
        return new PageInfo<>(list);
    }

    @Override
    public UmsShop getItem(Long id) {
        return this.getById(id);
    }

    @Override
    public UmsShop getMyShop() {
        Long shopId = ShopContextHolder.getShopId();
        if (shopId == null) {
            return null;
        }
        return this.getById(shopId);
    }

    @Override
    @Transactional
    public void update(UmsShop shop) {
        UmsShop dbShop = this.getById(shop.getId());
        if (dbShop == null) {
            Asserts.fail("店铺不存在");
        }
        
        shop.setUpdateTime(new Date());
        this.updateById(shop);
    }

    @Override
    @Transactional
    public void freeze(Long id, String reason) {
        UmsShop shop = this.getById(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        if (shop.getShopStatus() != 1) {
            Asserts.fail("只有营业中的店铺才能冻结");
        }
        
        shop.setShopStatus(2); // 冻结
        shop.setUpdateTime(new Date());
        this.updateById(shop);
        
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
        UmsShop shop = this.getById(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        if (shop.getShopStatus() != 2) {
            Asserts.fail("只有冻结的店铺才能解冻");
        }
        
        shop.setShopStatus(1); // 营业
        shop.setUpdateTime(new Date());
        this.updateById(shop);
        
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
        UmsShop shop = this.getById(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        
        shop.setShopStatus(0); // 关闭
        shop.setCloseTime(new Date());
        shop.setUpdateTime(new Date());
        this.updateById(shop);
        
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
        UmsShop shop = this.getById(id);
        if (shop == null) {
            Asserts.fail("店铺不存在");
        }
        if (shop.getShopStatus() != 0) {
            Asserts.fail("只有关闭的店铺才能重开");
        }
        
        shop.setShopStatus(1); // 营业
        shop.setCloseTime(null);
        shop.setUpdateTime(new Date());
        this.updateById(shop);
        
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
        QueryWrapper<UmsShop> wrapper = new QueryWrapper<>();
        wrapper.eq("shop_code", shopCode);
        List<UmsShop> list = shopMapper.selectList(wrapper);
        return list.isEmpty() ? null : list.get(0);
    }
}
