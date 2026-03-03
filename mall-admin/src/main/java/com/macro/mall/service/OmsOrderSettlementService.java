package com.macro.mall.service;

import com.macro.mall.model.OmsOrderSettlement;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 订单结算Service
 */
public interface OmsOrderSettlementService extends IService<OmsOrderSettlement> {

    /**
     * 创建订单结算记录
     */
    int create(OmsOrderSettlement settlement);

    /**
     * 更新结算记录
     */
    int update(OmsOrderSettlement settlement);

    /**
     * 获取结算详情
     */
    OmsOrderSettlement getDetail(Long id);

    /**
     * 根据订单ID获取结算记录
     */
    OmsOrderSettlement getByOrderId(Long orderId);

    /**
     * 分页查询结算记录
     */
    List<OmsOrderSettlement> list(Long shopId, Integer settlementStatus, Integer pageNum, Integer pageSize);

    /**
     * 执行结算(批量)
     */
    int settle(Long[] ids);

    /**
     * 取消结算
     */
    int cancel(Long id);
}
