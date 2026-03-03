package com.macro.mall.service;

import com.macro.mall.model.UmsShopMessage;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 商户通知Service
 */
public interface UmsShopMessageService extends IService<UmsShopMessage> {

    /**
     * 创建消息通知
     */
    int create(UmsShopMessage message);

    /**
     * 标记已读
     */
    int markRead(Long id);

    /**
     * 标记全部已读
     */
    int markAllRead(Long shopId);

    /**
     * 删除消息
     */
    int delete(Long id);

    /**
     * 获取消息详情
     */
    UmsShopMessage getDetail(Long id);

    /**
     * 分页查询消息列表
     */
    List<UmsShopMessage> list(Long shopId, String messageType, Integer isRead, Integer pageNum, Integer pageSize);

    /**
     * 获取未读数量
     */
    int getUnreadCount(Long shopId);
}
