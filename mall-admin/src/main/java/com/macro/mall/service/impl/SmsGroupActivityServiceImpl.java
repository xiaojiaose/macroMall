package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.SmsGroupActivityMapper;
import com.macro.mall.model.SmsGroupActivityExample;
import com.macro.mall.model.SmsGroupActivity;
import com.macro.mall.service.SmsGroupActivityService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

/**
 * 拼团活动Service实现
 */
@Service
public class SmsGroupActivityServiceImpl extends ServiceImpl<SmsGroupActivityMapper, SmsGroupActivity> implements SmsGroupActivityService {
    @Autowired
    private SmsGroupActivityMapper activityMapper;

    @Override
    public int create(SmsGroupActivity activity) {
        activity.setShopId(ShopContextHolder.getShopId());
        activity.setCreateTime(new Date());
        activity.setUpdateTime(new Date());
        activity.setSuccessCount(0);
        activity.setPersonCount(0);
        activity.setStatus(0);
        return this.save(activity) ? 1 : 0;
    }

    @Override
    public int update(SmsGroupActivity activity) {
        SmsGroupActivity dbActivity = this.getById(activity.getId());
        if (dbActivity == null) {
            Asserts.fail("活动不存在");
        }
        
        activity.setUpdateTime(new Date());
        return this.updateById(activity) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        SmsGroupActivity activity = this.getById(id);
        if (activity == null) {
            Asserts.fail("活动不存在");
        }
        return this.removeById(id) ? 1 : 0;
    }

    @Override
    public SmsGroupActivity getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<SmsGroupActivity> list(Long shopId, Integer status, Integer pageNum, Integer pageSize) {
        SmsGroupActivityExample example = new SmsGroupActivityExample();
        SmsGroupActivityExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (status != null) {
            criteria.andStatusEqualTo(status);
        }
        
        // use MyBatis-Plus wrapper-style query
        QueryWrapper<SmsGroupActivity> wrapper = new QueryWrapper<>();
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");
        return activityMapper.selectList(wrapper);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        SmsGroupActivity activity = this.getById(id);
        if (activity == null) {
            Asserts.fail("活动不存在");
        }
        
        activity.setStatus(status);
        activity.setUpdateTime(new Date());
        
        return this.updateById(activity) ? 1 : 0;
    }
}
