package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.SmsGroupActivityMapper;
import com.macro.mall.model.SmsGroupActivityExample;
import com.macro.mall.model.SmsGroupActivity;
import com.macro.mall.service.SmsGroupActivityService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 拼团活动Service实现
 */
@Service
public class SmsGroupActivityServiceImpl implements SmsGroupActivityService {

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
        return activityMapper.insert(activity);
    }

    @Override
    public int update(SmsGroupActivity activity) {
        SmsGroupActivity dbActivity = activityMapper.selectByPrimaryKey(activity.getId());
        if (dbActivity == null) {
            Asserts.fail("活动不存在");
        }
        
        activity.setUpdateTime(new Date());
        return activityMapper.updateByPrimaryKey(activity);
    }

    @Override
    public int delete(Long id) {
        SmsGroupActivity activity = activityMapper.selectByPrimaryKey(id);
        if (activity == null) {
            Asserts.fail("活动不存在");
        }
        return activityMapper.deleteByPrimaryKey(id);
    }

    @Override
    public SmsGroupActivity getDetail(Long id) {
        return activityMapper.selectByPrimaryKey(id);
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
        
        example.setOrderByClause("create_time DESC");
        return activityMapper.selectByExample(example);
    }

    @Override
    public int updateStatus(Long id, Integer status) {
        SmsGroupActivity activity = activityMapper.selectByPrimaryKey(id);
        if (activity == null) {
            Asserts.fail("活动不存在");
        }
        
        activity.setStatus(status);
        activity.setUpdateTime(new Date());
        
        return activityMapper.updateByPrimaryKey(activity);
    }
}
