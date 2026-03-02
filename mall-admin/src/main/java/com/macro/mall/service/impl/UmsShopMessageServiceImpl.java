package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopMessageMapper;
import com.macro.mall.model.UmsShopMessageExample;
import com.macro.mall.model.UmsShopMessage;
import com.macro.mall.service.UmsShopMessageService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 商户通知Service实现
 */
@Service
public class UmsShopMessageServiceImpl implements UmsShopMessageService {

    @Autowired
    private UmsShopMessageMapper messageMapper;

    @Override
    public int create(UmsShopMessage message) {
        message.setShopId(ShopContextHolder.getShopId());
        message.setCreateTime(new Date());
        message.setIsRead(0);
        
        return messageMapper.insert(message);
    }

    @Override
    public int markRead(Long id) {
        UmsShopMessage message = messageMapper.selectByPrimaryKey(id);
        if (message == null) {
            Asserts.fail("消息不存在");
        }
        
        message.setIsRead(1);
        message.setReadTime(new Date());
        
        return messageMapper.updateByPrimaryKey(message);
    }

    @Override
    public int markAllRead(Long shopId) {
        UmsShopMessageExample example = new UmsShopMessageExample();
        example.createCriteria().andShopIdEqualTo(shopId).andIsReadEqualTo(0);
        
        UmsShopMessage message = new UmsShopMessage();
        message.setIsRead(1);
        message.setReadTime(new Date());
        
        return messageMapper.updateByExampleSelective(message, example);
    }

    @Override
    public int delete(Long id) {
        UmsShopMessage message = messageMapper.selectByPrimaryKey(id);
        if (message == null) {
            Asserts.fail("消息不存在");
        }
        return messageMapper.deleteByPrimaryKey(id);
    }

    @Override
    public UmsShopMessage getDetail(Long id) {
        return messageMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<UmsShopMessage> list(Long shopId, String messageType, Integer isRead, Integer pageNum, Integer pageSize) {
        UmsShopMessageExample example = new UmsShopMessageExample();
        UmsShopMessageExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (messageType != null) {
            criteria.andMessageTypeEqualTo(messageType);
        }
        if (isRead != null) {
            criteria.andIsReadEqualTo(isRead);
        }
        
        example.setOrderByClause("is_read ASC, create_time DESC");
        return messageMapper.selectByExample(example);
    }

    @Override
    public int getUnreadCount(Long shopId) {
        UmsShopMessageExample example = new UmsShopMessageExample();
        example.createCriteria().andShopIdEqualTo(shopId).andIsReadEqualTo(0);
        
        return (int) messageMapper.countByExample(example);
    }
}
