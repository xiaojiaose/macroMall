package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopMessageMapper;
import com.macro.mall.model.UmsShopMessage;
import com.macro.mall.service.UmsShopMessageService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;

import java.util.Date;
import java.util.List;

/**
 * 商户通知Service实现
 */
@Service
public class UmsShopMessageServiceImpl extends ServiceImpl<UmsShopMessageMapper, UmsShopMessage> implements UmsShopMessageService {

    @Autowired
    private UmsShopMessageMapper messageMapper;

    @Override
    public int create(UmsShopMessage message) {
        message.setShopId(ShopContextHolder.getShopId());
        message.setCreateTime(new Date());
        message.setIsRead(0);
        
        return this.save(message) ? 1 : 0;
    }

    @Override
    public int markRead(Long id) {
        UmsShopMessage message = this.getById(id);
        if (message == null) {
            Asserts.fail("消息不存在");
        }
        
        message.setIsRead(1);
        message.setReadTime(new Date());
        
        return this.updateById(message) ? 1 : 0;
    }

    @Override
    public int markAllRead(Long shopId) {
        UpdateWrapper<UmsShopMessage> wrapper = new UpdateWrapper<>();
        wrapper.eq("shop_id", shopId);
        wrapper.eq("is_read", 0);
        wrapper.set("is_read", 1);
        wrapper.set("read_time", new Date());
        
        return this.update(wrapper) ? 1 : 0;
    }

    @Override
    public int delete(Long id) {
        UmsShopMessage message = this.getById(id);
        if (message == null) {
            Asserts.fail("消息不存在");
        }
        return this.removeById(id) ? 1 : 0;
    }

    @Override
    public UmsShopMessage getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<UmsShopMessage> list(Long shopId, String messageType, Integer isRead, Integer pageNum, Integer pageSize) {
        QueryWrapper<UmsShopMessage> wrapper = new QueryWrapper<>();
        
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (messageType != null) {
            wrapper.eq("message_type", messageType);
        }
        if (isRead != null) {
            wrapper.eq("is_read", isRead);
        }
        
        wrapper.orderByAsc("is_read");
        wrapper.orderByDesc("create_time");
        return messageMapper.selectList(wrapper);
    }

    @Override
    public int getUnreadCount(Long shopId) {
        QueryWrapper<UmsShopMessage> wrapper = new QueryWrapper<>();
        wrapper.eq("shop_id", shopId);
        wrapper.eq("is_read", 0);
        
        return Math.toIntExact(this.count(wrapper));
    }
}
