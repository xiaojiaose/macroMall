package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopSettlementAccountMapper;
import com.macro.mall.model.UmsShopSettlementAccountExample;
import com.macro.mall.model.UmsShopSettlementAccount;
import com.macro.mall.service.UmsShopSettlementAccountService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 店铺结算账户Service实现
 */
@Service
public class UmsShopSettlementAccountServiceImpl implements UmsShopSettlementAccountService {

    @Autowired
    private UmsShopSettlementAccountMapper accountMapper;

    @Override
    public int create(UmsShopSettlementAccount account) {
        account.setShopId(ShopContextHolder.getShopId());
        account.setCreateTime(new Date());
        account.setUpdateTime(new Date());
        account.setStatus(1);
        
        // 如果是第一个账户,设为默认
        UmsShopSettlementAccountExample example = new UmsShopSettlementAccountExample();
        example.createCriteria().andShopIdEqualTo(account.getShopId());
        long count = accountMapper.countByExample(example);
        if (count == 0) {
            account.setIsDefault(1);
        }
        
        return accountMapper.insert(account);
    }

    @Override
    public int update(UmsShopSettlementAccount account) {
        UmsShopSettlementAccount dbAccount = accountMapper.selectByPrimaryKey(account.getId());
        if (dbAccount == null) {
            Asserts.fail("账户不存在");
        }
        
        account.setUpdateTime(new Date());
        return accountMapper.updateByPrimaryKey(account);
    }

    @Override
    public int delete(Long id) {
        UmsShopSettlementAccount account = accountMapper.selectByPrimaryKey(id);
        if (account == null) {
            Asserts.fail("账户不存在");
        }
        return accountMapper.deleteByPrimaryKey(id);
    }

    @Override
    public UmsShopSettlementAccount getDetail(Long id) {
        return accountMapper.selectByPrimaryKey(id);
    }

    @Override
    public UmsShopSettlementAccount getByShopId(Long shopId) {
        UmsShopSettlementAccountExample example = new UmsShopSettlementAccountExample();
        example.createCriteria().andShopIdEqualTo(shopId).andIsDefaultEqualTo(1);
        List<UmsShopSettlementAccount> list = accountMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public int setDefault(Long id, Long shopId) {
        // 先取消其他默认账户
        UmsShopSettlementAccountExample example = new UmsShopSettlementAccountExample();
        example.createCriteria().andShopIdEqualTo(shopId).andIsDefaultEqualTo(1);
        List<UmsShopSettlementAccount> accounts = accountMapper.selectByExample(example);
        for (UmsShopSettlementAccount account : accounts) {
            account.setIsDefault(0);
            accountMapper.updateByPrimaryKey(account);
        }
        
        // 设置新的默认账户
        UmsShopSettlementAccount newAccount = accountMapper.selectByPrimaryKey(id);
        newAccount.setIsDefault(1);
        newAccount.setUpdateTime(new Date());
        
        return accountMapper.updateByPrimaryKey(newAccount);
    }

    @Override
    public List<UmsShopSettlementAccount> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        UmsShopSettlementAccountExample example = new UmsShopSettlementAccountExample();
        UmsShopSettlementAccountExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (status != null) {
            criteria.andStatusEqualTo(status);
        }
        
        example.setOrderByClause("is_default DESC, create_time DESC");
        return accountMapper.selectByExample(example);
    }
}
