package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.SmsFullReduceMapper;
import com.macro.mall.model.SmsFullReduceExample;
import com.macro.mall.model.SmsFullReduce;
import com.macro.mall.service.SmsFullReduceService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

/**
 * 满减满折活动Service实现
 */
@Service
public class SmsFullReduceServiceImpl extends ServiceImpl<SmsFullReduceMapper, SmsFullReduce> implements SmsFullReduceService {
    @Autowired
    private SmsFullReduceMapper fullReduceMapper;

    @Override
    public int create(SmsFullReduce fullReduce) {
        fullReduce.setShopId(ShopContextHolder.getShopId());
        fullReduce.setCreateTime(new Date());
        fullReduce.setUpdateTime(new Date());
        fullReduce.setStatus(0);
        return this.save(fullReduce) ? 1 : 0;
    }

    @Override
    public int update(SmsFullReduce fullReduce) {
        SmsFullReduce dbFullReduce = this.getById(fullReduce.getId());
        if (dbFullReduce == null) {
            Asserts.fail("活动不存在");
        }
        
        fullReduce.setUpdateTime(new Date());
        return this.updateById(fullReduce) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        SmsFullReduce fullReduce = this.getById(id);
        if (fullReduce == null) {
            Asserts.fail("活动不存在");
        }
        return this.removeById(id) ? 1 : 0;
    }

    @Override
    public SmsFullReduce getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<SmsFullReduce> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        QueryWrapper<SmsFullReduce> wrapper = new QueryWrapper<>();
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return fullReduceMapper.selectList(wrapper);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        SmsFullReduce fullReduce = this.getById(id);
        if (fullReduce == null) {
            Asserts.fail("活动不存在");
        }
        
        fullReduce.setStatus(status);
        fullReduce.setUpdateTime(new Date());
        return this.updateById(fullReduce) ? 1 : 0;
    }
}
