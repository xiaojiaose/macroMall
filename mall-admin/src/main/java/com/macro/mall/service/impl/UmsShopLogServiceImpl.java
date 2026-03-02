package com.macro.mall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.macro.mall.mapper.UmsShopLogMapper;
import com.macro.mall.model.UmsShopLog;
import com.macro.mall.model.UmsShopLogExample;
import com.macro.mall.service.UmsShopLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商户操作日志Service实现
 * Created by macro on 2026/3/2.
 */
@Service
public class UmsShopLogServiceImpl implements UmsShopLogService {
    
    @Autowired
    private UmsShopLogMapper shopLogMapper;

    @Override
    public void create(UmsShopLog log) {
        shopLogMapper.insert(log);
    }

    @Override
    public PageInfo<UmsShopLog> list(Long shopId, String operateType, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        UmsShopLogExample example = new UmsShopLogExample();
        UmsShopLogExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (StrUtil.isNotEmpty(operateType)) {
            criteria.andOperateTypeEqualTo(operateType);
        }
        example.setOrderByClause("create_time desc");
        
        List<UmsShopLog> list = shopLogMapper.selectByExample(example);
        return new PageInfo<>(list);
    }

    @Override
    public UmsShopLog getItem(Long id) {
        return shopLogMapper.selectByPrimaryKey(id);
    }
}
