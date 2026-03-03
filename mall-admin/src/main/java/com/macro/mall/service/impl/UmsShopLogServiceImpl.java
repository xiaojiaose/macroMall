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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.List;

/**
 * 商户操作日志Service实现
 * Created by macro on 2026/3/2.
 */
@Service
public class UmsShopLogServiceImpl extends ServiceImpl<UmsShopLogMapper, UmsShopLog> implements UmsShopLogService {
    @Autowired
    private UmsShopLogMapper shopLogMapper;
    

    @Override
    public void create(UmsShopLog log) {
        this.save(log);
    }

    @Override
    public PageInfo<UmsShopLog> list(Long shopId, String operateType, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        
        QueryWrapper<UmsShopLog> wrapper = new QueryWrapper<>();
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (StrUtil.isNotEmpty(operateType)) {
            wrapper.eq("operate_type", operateType);
        }
        wrapper.orderByDesc("create_time");
        
        List<UmsShopLog> list = shopLogMapper.selectList(wrapper);
        return new PageInfo<>(list);
    }

    @Override
    public UmsShopLog getItem(Long id) {
        return this.getById(id);
    }
}
