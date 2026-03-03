package com.macro.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.macro.mall.model.OmsOrder;
import com.macro.mall.model.OmsOrderSplit;

/**
 * 订单拆分Service
 * 将多店铺订单拆分为子订单
 * Created by macro on 2026/3/2.
 */
public interface OmsOrderSplitService extends IService<OmsOrderSplit> {

    /**
     * 拆分订单
     * 根据订单中的商品按店铺分组,生成子订单
     * 
     * @param order 父订单
     * @return 拆分是否成功
     */
    boolean splitOrder(OmsOrder order);

    /**
     * 获取订单的子订单列表
     * @param orderId 父订单ID
     * @return 子订单列表
     */
    java.util.List<OmsOrderSplit> getSplitList(Long orderId);

    /**
     * 获取子订单详情
     * @param splitId 子订单ID
     * @return 子订单
     */
    OmsOrderSplit getSplitDetail(Long splitId);

    /**
     * 计算订单运费
     * @param orderId 订单ID
     * @return 总运费
     */
    java.math.BigDecimal calculateFreight(Long orderId);
}
