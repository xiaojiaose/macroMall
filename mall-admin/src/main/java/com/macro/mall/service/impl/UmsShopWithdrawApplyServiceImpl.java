package com.macro.mall.service.impl;

import com.macro.mall.common.exception.Asserts;
import com.macro.mall.mapper.UmsShopWithdrawApplyMapper;
import com.macro.mall.model.UmsShopWithdrawApplyExample;
import com.macro.mall.model.UmsShopWithdrawApply;
import com.macro.mall.service.UmsShopWithdrawApplyService;
import com.macro.mall.common.util.ShopContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 提现申请Service实现
 */
@Service
public class UmsShopWithdrawApplyServiceImpl implements UmsShopWithdrawApplyService {

    @Autowired
    private UmsShopWithdrawApplyMapper withdrawApplyMapper;

    @Autowired
    private com.macro.mall.mapper.UmsShopAccountFlowMapper shopAccountFlowMapper;

    @Override
    public int create(UmsShopWithdrawApply apply) {
        // 生成申请编号
        apply.setApplyNo("W" + System.currentTimeMillis());
        apply.setShopId(ShopContextHolder.getShopId());
        apply.setCreateTime(new Date());
        apply.setUpdateTime(new Date());
        apply.setApplyStatus(0);
        
        // 计算手续费(暂定1%)
        BigDecimal feeRate = new BigDecimal("0.01");
        BigDecimal feeAmount = apply.getApplyAmount().multiply(feeRate);
        apply.setFeeAmount(feeAmount);
        
        // 实际到账金额
        apply.setActualAmount(apply.getApplyAmount().subtract(feeAmount));
        
        // 验证提现金额不超过上限
        BigDecimal maxAmount = new BigDecimal("1000000.00");
        if (apply.getApplyAmount().compareTo(maxAmount) > 0) {
            Asserts.fail("单次提现金额不超过100万元");
        }
        
        return withdrawApplyMapper.insert(apply);
    }

    @Override
    public int audit(Long id, Integer status, String rejectReason, String auditRemark) {
        UmsShopWithdrawApply apply = withdrawApplyMapper.selectByPrimaryKey(id);
        if (apply == null) {
            Asserts.fail("提现申请不存在");
        }
        
        if (apply.getApplyStatus() != 0) {
            Asserts.fail("申请已处理,无法重复审核");
        }
        
        apply.setApplyStatus(status);
        apply.setRejectReason(rejectReason);
        apply.setAuditRemark(auditRemark);
        apply.setAuditTime(new Date());
        apply.setUpdateTime(new Date());
        
        // 设置审核人信息
        apply.setAuditorId(ShopContextHolder.getShopId());
        
        return withdrawApplyMapper.updateByPrimaryKey(apply);
    }

    @Override
    public int transfer(Long id, String transferRemark) {
        UmsShopWithdrawApply apply = withdrawApplyMapper.selectByPrimaryKey(id);
        if (apply == null) {
            Asserts.fail("提现申请不存在");
        }
        
        if (apply.getApplyStatus() != 1) {
            Asserts.fail("只有审核通过的申请才能执行转账");
        }
        
        apply.setApplyStatus(3);
        apply.setTransferTime(new Date());
        apply.setTransferRemark(transferRemark);
        apply.setUpdateTime(new Date());
        
        return withdrawApplyMapper.updateByPrimaryKey(apply);
    }

    @Override
    public UmsShopWithdrawApply getDetail(Long id) {
        return withdrawApplyMapper.selectByPrimaryKey(id);
    }

    @Override
    public List<UmsShopWithdrawApply> list(Long shopId, Integer applyStatus, Integer pageNum, Integer pageSize) {
        UmsShopWithdrawApplyExample example = new UmsShopWithdrawApplyExample();
        UmsShopWithdrawApplyExample.Criteria criteria = example.createCriteria();
        
        if (shopId != null) {
            criteria.andShopIdEqualTo(shopId);
        }
        if (applyStatus != null) {
            criteria.andApplyStatusEqualTo(applyStatus);
        }
        
        example.setOrderByClause("create_time DESC");
        return withdrawApplyMapper.selectByExample(example);
    }

    @Override
    public BigDecimal getAvailableAmount(Long shopId) {
        // 从账户流水计算可提现金额: 余额
        // 这里通过查询最后一条账户流水获取当前余额
        com.macro.mall.model.UmsShopAccountFlowExample example = new com.macro.mall.model.UmsShopAccountFlowExample();
        example.createCriteria().andShopIdEqualTo(shopId);
        example.setOrderByClause("create_time DESC");
        
        List<com.macro.mall.model.UmsShopAccountFlow> flowList = shopAccountFlowMapper.selectByExample(example);
        if (flowList != null && !flowList.isEmpty()) {
            return flowList.get(0).getBalance() == null ? BigDecimal.ZERO : flowList.get(0).getBalance();
        }
        
        return BigDecimal.ZERO;
    }
}
