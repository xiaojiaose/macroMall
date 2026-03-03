package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.OmsOrderSettlementMapper;
import com.macro.mall.model.OmsOrderSettlement;
import com.macro.mall.service.OmsOrderSettlementService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.Date;
import java.util.List;

@Service
public class OmsOrderSettlementServiceImpl extends ServiceImpl<OmsOrderSettlementMapper, OmsOrderSettlement> implements OmsOrderSettlementService {

    @Autowired
    private OmsOrderSettlementMapper settlementMapper;

    @Override
    public int create(OmsOrderSettlement settlement) {
        settlement.setShopId(ShopContextHolder.getShopId());
        settlement.setCreateTime(new Date());
        settlement.setUpdateTime(new Date());
        settlement.setSettlementStatus(0);
        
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
        
        settlement.setSettlementPeriod(7);
        Date expectTime = new Date();
        expectTime.setTime(expectTime.getTime() + 7L * 24 * 60 * 60 * 1000);
        settlement.setExpectSettlementTime(expectTime);
        
        return this.save(settlement) ? 1 : 0;
    }

    @Override
    public int update(OmsOrderSettlement settlement) {
        OmsOrderSettlement dbSettlement = this.getById(settlement.getId());
        if (dbSettlement == null) {
            Asserts.fail("结算记录不存在");
        }
        
        settlement.setUpdateTime(new Date());
        return this.updateById(settlement) ? 1 : 0;
    }

    @Override
    public OmsOrderSettlement getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public OmsOrderSettlement getByOrderId(Long orderId) {
        QueryWrapper<OmsOrderSettlement> wrapper = new QueryWrapper<>();
        wrapper.eq("order_id", orderId);
        List<OmsOrderSettlement> list = settlementMapper.selectList(wrapper);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<OmsOrderSettlement> list(Long shopId, Integer settlementStatus, Integer pageNum, Integer pageSize) {
        QueryWrapper<OmsOrderSettlement> wrapper = new QueryWrapper<>();
        
        if (shopId != null) {
            wrapper.eq("shop_id", shopId);
        }
        if (settlementStatus != null) {
            wrapper.eq("settlement_status", settlementStatus);
        }
        
        wrapper.orderByDesc("create_time");
        return settlementMapper.selectList(wrapper);
    }

    @Override
    public int settle(Long[] ids) {
        int count = 0;
        for (Long id : ids) {
            OmsOrderSettlement settlement = this.getById(id);
            if (settlement != null && settlement.getSettlementStatus() == 0) {
                settlement.setSettlementStatus(1);
                settlement.setSettlementTime(new Date());
                settlement.setUpdateTime(new Date());
                this.updateById(settlement);
                count++;
            }
        }
        return count;
    }

    @Override
    public int cancel(Long id) {
        OmsOrderSettlement settlement = this.getById(id);
        if (settlement == null) {
            Asserts.fail("结算记录不存在");
        }
        
        if (settlement.getSettlementStatus() == 1) {
            Asserts.fail("已结算的记录无法取消");
        }
        
        settlement.setSettlementStatus(2);
        settlement.setUpdateTime(new Date());
        
        return this.updateById(settlement) ? 1 : 0;
    }
}
