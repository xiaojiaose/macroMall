package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.OmsOrderItemMapper;
import com.macro.mall.mapper.OmsOrderMapper;
import com.macro.mall.model.OmsOrder;
import com.macro.mall.model.OmsOrderExample;
import com.macro.mall.model.OmsOrderItem;
import com.macro.mall.model.OmsOrderItemExample;
import com.macro.mall.model.OmsOrderSplit;
import com.macro.mall.model.OmsOrderSplitExample;
import com.macro.mall.mapper.OmsOrderSplitMapper;
import com.macro.mall.service.OmsOrderSplitService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 订单拆分Service实现
 * 将多店铺订单拆分为子订单
 * Created by macro on 2026/3/2.
 */
@Service
public class OmsOrderSplitServiceImpl extends ServiceImpl<OmsOrderSplitMapper, OmsOrderSplit> implements OmsOrderSplitService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(OmsOrderSplitServiceImpl.class);
    
    @Autowired
    private OmsOrderMapper orderMapper;
    
    @Autowired
    private OmsOrderItemMapper orderItemMapper;

    @Autowired
    private OmsOrderSplitMapper orderSplitMapper;
    
    
    

    @Override
    @Transactional
    public boolean splitOrder(OmsOrder order) {
        if (order == null || order.getId() == null) {
            Asserts.fail("订单不存在");
        }
        
        // 检查订单状态,只有待拆单的订单才能拆分
        if (order.getSplitStatus() == null || order.getSplitStatus() != 1) {
            Asserts.fail("订单状态不正确,无法拆单");
        }
        
        // 查询订单商品
        OmsOrderItemExample itemExample = new OmsOrderItemExample();
        itemExample.createCriteria().andOrderIdEqualTo(order.getId());
        List<OmsOrderItem> orderItems = orderItemMapper.selectByExample(itemExample);
        
        if (orderItems == null || orderItems.isEmpty()) {
            Asserts.fail("订单商品为空,无法拆单");
        }
        
        // 按店铺ID分组
        Map<Long, List<OmsOrderItem>> itemsByShop = orderItems.stream()
                .collect(Collectors.groupingBy(OmsOrderItem::getShopId));
        
        // 生成子订单
        int splitCount = 0;
        for (Map.Entry<Long, List<OmsOrderItem>> entry : itemsByShop.entrySet()) {
            Long shopId = entry.getKey();
            List<OmsOrderItem> shopItems = entry.getValue();
            
            // 创建子订单
            OmsOrderSplit split = createSplitOrder(order, shopId, shopItems);
            splitCount++;
            
            LOGGER.info("创建子订单: splitNo={}, shopId={}, itemCount={}", 
                    split.getSplitNo(), shopId, shopItems.size());
        }
        
        // 更新父订单状态
        order.setSplitStatus(2); // 已拆单
        order.setSplitTime(new Date());
        orderMapper.updateByPrimaryKeySelective(order);
        
        LOGGER.info("订单拆分完成: orderId={}, 子订单数={}", order.getId(), splitCount);
        return true;
    }
    
    /**
     * 创建子订单
     */
    private OmsOrderSplit createSplitOrder(OmsOrder order, Long shopId, List<OmsOrderItem> items) {
        // 计算子订单金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal discountAmount = BigDecimal.ZERO;
        
        for (OmsOrderItem item : items) {
            if (item.getTotalPrice() != null) {
                totalAmount = totalAmount.add(item.getTotalPrice());
            }
        }
        
        // 计算运费(简化版:每个子订单固定10元,实际应调用运费计算逻辑)
        BigDecimal freightAmount = calculateShopFreight(shopId, items);
        
        // 实付金额 = 商品金额 + 运费 - 优惠(简化,按比例分配)
        BigDecimal payAmount = totalAmount.add(freightAmount).subtract(discountAmount);
        
        // 生成子订单编号
        String splitNo = "SP" + System.currentTimeMillis() + String.format("%03d", shopId % 1000);
        
        // 创建子订单(这里需要实际保存到数据库,简化处理)
        OmsOrderSplit split = new OmsOrderSplit();
        split.setSplitNo(splitNo);
        split.setOrderId(order.getId());
        split.setOrderNo(order.getOrderSn());
        split.setShopId(shopId);
        split.setShopName("店铺" + shopId); // 实际应查询店铺名称
        split.setMemberId(order.getMemberId());
        split.setTotalAmount(totalAmount);
        split.setFreightAmount(freightAmount);
        split.setDiscountAmount(discountAmount);
        split.setPayAmount(payAmount);
        split.setConfirmStatus(0);
        split.setDeleteStatus(0);
        split.setSplitStatus(2);
        split.setCreateTime(new Date());
        
        // 保存子订单到数据库
        this.save(split);
        
        return split;
    }
    
    /**
     * 计算单个店铺的运费
     * 简化实现: 固定运费
     * 实际应根据运费模板计算
     */
    private BigDecimal calculateShopFreight(Long shopId, List<OmsOrderItem> items) {
        // 计算总件数
        int totalQuantity = items.stream()
                .mapToInt(item -> item.getQuantity() != null ? item.getQuantity() : 0)
                .sum();
        
        // 简化: 10元基础运费,每超过5件加5元
        BigDecimal baseFreight = new BigDecimal("10.00");
        if (totalQuantity > 5) {
            int extra = (totalQuantity - 5) / 5;
            baseFreight = baseFreight.add(new BigDecimal(extra * 5));
        }
        
        return baseFreight;
    }

    @Override
    public List<OmsOrderSplit> getSplitList(Long orderId) {
        QueryWrapper<OmsOrderSplit> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId).eq("delete_status", 0).orderByDesc("create_time");
        return orderSplitMapper.selectList(wrapper);
    }

    @Override
    public OmsOrderSplit getSplitDetail(Long splitId) {
        return this.getById(splitId);
    }


    @Override
    public BigDecimal calculateFreight(Long orderId) {
        // 查询订单商品
        OmsOrderItemExample itemExample = new OmsOrderItemExample();
        itemExample.createCriteria().andOrderIdEqualTo(orderId);
        List<OmsOrderItem> orderItems = orderItemMapper.selectByExample(itemExample);
        
        // 按店铺分组计算运费
        Map<Long, List<OmsOrderItem>> itemsByShop = orderItems.stream()
                .collect(Collectors.groupingBy(OmsOrderItem::getShopId));
        
        BigDecimal totalFreight = BigDecimal.ZERO;
        for (Map.Entry<Long, List<OmsOrderItem>> entry : itemsByShop.entrySet()) {
            BigDecimal shopFreight = calculateShopFreight(entry.getKey(), entry.getValue());
            totalFreight = totalFreight.add(shopFreight);
        }
        
        return totalFreight;
    }
}
