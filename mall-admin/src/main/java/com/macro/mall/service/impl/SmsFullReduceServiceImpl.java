package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.SmsFullReduceMapper;
import com.macro.mall.model.SmsFullReduceExample;
import com.macro.mall.model.SmsFullReduce;
import com.macro.mall.service.SmsFullReduceService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 满减满折活动Service实现
 */
@Service
public class SmsFullReduceServiceImpl implements SmsFullReduceService {

    @Autowired
    private SmsFullReduceMapper fullReduceMapper;

    @Override
    public int create(SmsFullReduce fullReduce) {
        fullReduce.setShopId(ShopContextHolder.getShopId());
        fullReduce.setCreateTime(new Date());
        fullReduce.setUpdateTime(new Date());
        fullReduce.setStatus(0);
        return fullReduceMapper.insert(fullReduce);
    }

    @Override
    public int update(SmsFullReduce fullReduce) {
        SmsFullReduce dbFullReduce = fullReduceMapper.selectByPrimaryKey(fullReduce.getId());
        if (dbFullReduce == null) {
            Asserts.fail("活动不存在");
        }
        
        fullReduce.setUpdateTime(new Date());
        return fullReduceMapper.updateByPrimaryKey(fullReduce);
    }

    @Override
    public int delete(Long id) {
        SmsFullReduce fullReduce = fullReduceMapper.selectByPrimaryKey(id);
        if (fullReduce == null) {
            Asserts.fail("活动不存在");
        }
        return fullReduceMapper.deleteByPrimaryKey(id);
    }

    @Override
    public SmsFullReduce getDetail(Long id) {
        return fullReduceMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<SmsFullReduce> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        SmsFullReduceExample example = new SmsFullReduceExample();
        SmsFullReduceExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (status != null) {
            criteria.andStatusEqualTo(status);
        }
        
        example.setOrderByClause("create_time DESC");
        return fullReduceMapper.selectByExample(example);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        SmsFullReduce fullReduce = fullReduceMapper.selectByPrimaryKey(id);
        if (fullReduce == null) {
            Asserts.fail("活动不存在");
        }
        
        fullReduce.setStatus(status);
        fullReduce.setUpdateTime(new Date());
        
        return fullReduceMapper.updateByPrimaryKey(fullReduce);
    }
}
