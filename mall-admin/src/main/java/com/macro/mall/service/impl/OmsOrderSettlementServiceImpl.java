package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.OmsOrderSettlementMapper;
import com.macro.mall.model.OmsOrderSettlementExample;
import com.macro.mall.model.OmsOrderSettlement;
import com.macro.mall.service.OmsOrderSettlementService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 订单结算Service实现
 */
@Service
public class OmsOrderSettlementServiceImpl implements OmsOrderSettlementService {

    @Autowired
    private OmsOrderSettlementMapper settlementMapper;

    @Override
    public int create(OmsOrderSettlement settlement) {
        settlement.setShopId(ShopContextHolder.getShopId());
        settlement.setCreateTime(new Date());
        settlement.setUpdateTime(new Date());
        settlement.setSettlementStatus(0);
        
        // 计算结算金额 = 订单金额 + 运费 - 优惠 - 退款 - 抽成
        // settlementAmount = orderAmount + freightAmount - couponAmount - refundAmount - commissionAmount
        // 简化计算
        if (settlement.getCommissionRate() == null) {
            settlement.setCommissionRate(new java.math.BigDecimal("0"));
        }
        if (settlement.getCommissionAmount() == null) {
            settlement.setCommissionAmount(new java.math.BigDecimal("0"));
        }
        
        java.math.BigDecimal settlementAmount = settlement.getOrderAmount()
            .add(settlement.getFreightAmount() == null ? java.math.BigDecimal.ZERO : settlement.getFreightAmount())
            .subtract(settlement.getCouponAmount() == null ? java.math.BigDecimal.ZERO : settlement.getCouponAmount())
            .subtract(settlement.getRefundAmount() == null ? java.math.BigDecimal.ZERO : settlement.getRefundAmount())
            .subtract(settlement.getCommissionAmount());
        
        settlement.setSettlementAmount(settlementAmount);
        
        // 设置预计结算时间(订单确认收货后 + 结算周期)
        settlement.setSettlementPeriod(7); // 默认7天
        Date expectTime = new Date();
        expectTime.setTime(expectTime.getTime() + 7L * 24 * 60 * 60 * 1000);
        settlement.setExpectSettlementTime(expectTime);
        
        return settlementMapper.insert(settlement);
    }

    @Override
    public int update(OmsOrderSettlement settlement) {
        OmsOrderSettlement dbSettlement = settlementMapper.selectByPrimaryKey(settlement.getId());
        if (dbSettlement == null) {
            Asserts.fail("结算记录不存在");
        }
        
        settlement.setUpdateTime(new Date());
        return settlementMapper.updateByPrimaryKey(settlement);
    }

    @Override
    public OmsOrderSettlement getDetail(Long id) {
        return settlementMapper.selectByPrimaryKey(id);
    }

    @Override
    public OmsOrderSettlement getByOrderId(Long orderId) {
        OmsOrderSettlementExample example = new OmsOrderSettlementExample();
        example.createCriteria().andOrderIdEqualTo(orderId);
        List<OmsOrderSettlement> list = settlementMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<OmsOrderSettlement> list(Long shopId, Integer settlementStatus, Integer pageNum, Integer pageSize) {
        OmsOrderSettlementExample example = new OmsOrderSettlementExample();
        OmsOrderSettlementExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (settlementStatus != null) {
            criteria.andSettlementStatusEqualTo(settlementStatus);
        }
        
        example.setOrderByClause("create_time DESC");
        return settlementMapper.selectByExample(example);
    }

    @Override
    public int settle(Long[] ids) {
        int count = 0;
        for (Long id : ids) {
            OmsOrderSettlement settlement = settlementMapper.selectByPrimaryKey(id);
            if (settlement != null && settlement.getSettlementStatus() == 0) {
                settlement.setSettlementStatus(1);
                settlement.setSettlementTime(new Date());
                settlement.setUpdateTime(new Date());
                settlementMapper.updateByPrimaryKey(settlement);
                count++;
            }
        }
        return count;
    }

    @Override
    public int cancel(Long id) {
        OmsOrderSettlement settlement = settlementMapper.selectByPrimaryKey(id);
        if (settlement == null) {
            Asserts.fail("结算记录不存在");
        }
        
        if (settlement.getSettlementStatus() == 1) {
            Asserts.fail("已结算的记录无法取消");
        }
        
        settlement.setSettlementStatus(2);
        settlement.setUpdateTime(new Date());
        
        return settlementMapper.updateByPrimaryKey(settlement);
    }
}
