package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopSettlementAccountMapper;
import com.macro.mall.model.UmsShopSettlementAccountExample;
import com.macro.mall.model.UmsShopSettlementAccount;
import com.macro.mall.service.UmsShopSettlementAccountService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

/**
 * 店铺结算账户Service实现
 */
@Service
public class UmsShopSettlementAccountServiceImpl extends ServiceImpl<UmsShopSettlementAccountMapper, UmsShopSettlementAccount> implements UmsShopSettlementAccountService {
    @Autowired
    private UmsShopSettlementAccountMapper accountMapper;
    

    @Override
    public int create(UmsShopSettlementAccount account) {
        account.setShopId(ShopContextHolder.getShopId());
        account.setCreateTime(new Date());
        account.setUpdateTime(new Date());
        account.setStatus(1);
        
        // 如果是第一个账户,设为默认
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UmsShopSettlementAccount> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper.eq("shop_id", account.getShopId());
        long count = accountMapper.selectList(wrapper).size();
        if (count == 0) {
            account.setIsDefault(1);
        }
        
        return this.save(account) ? 1 : 0;
    }

    @Override
    public int update(UmsShopSettlementAccount account) {
        UmsShopSettlementAccount dbAccount = this.getById(account.getId());
        if (dbAccount == null) {
            Asserts.fail("账户不存在");
        }
        
        account.setUpdateTime(new Date());
        return this.updateById(account) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        UmsShopSettlementAccount account = this.getById(id);
        if (account == null) {
            Asserts.fail("账户不存在");
        }
        return this.removeById(id) ? 1 : 0;
    }

    @Override
    public UmsShopSettlementAccount getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public UmsShopSettlementAccount getByShopId(Long shopId) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UmsShopSettlementAccount> wrapper2 = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper2.eq("shop_id", shopId).eq("is_default", 1);
        List<UmsShopSettlementAccount> list = accountMapper.selectList(wrapper2);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public int setDefault(Long id, Long shopId) {
        // 先取消其他默认账户
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UmsShopSettlementAccount> wrapper3 = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        wrapper3.eq("shop_id", shopId).eq("is_default", 1);
        List<UmsShopSettlementAccount> accounts = accountMapper.selectList(wrapper3);
        for (UmsShopSettlementAccount account : accounts) {
            account.setIsDefault(0);
            this.updateById(account);
        }
        
        // 设置新的默认账户
        UmsShopSettlementAccount newAccount = this.getById(id);
        newAccount.setIsDefault(1);
        newAccount.setUpdateTime(new Date());
        
        return this.updateById(newAccount) ? 1 : 0;
    }

    @Override
    public List<UmsShopSettlementAccount> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UmsShopSettlementAccount> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("is_default").orderByDesc("create_time");
        return accountMapper.selectList(wrapper);
    }
}
