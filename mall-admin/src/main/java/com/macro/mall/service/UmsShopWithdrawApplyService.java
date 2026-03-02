package com.macro.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.macro.mall.model.UmsShopWithdrawApply;

import java.util.List;

/**
 * 提现申请Service
 */
public interface UmsShopWithdrawApplyService extends IService<UmsShopWithdrawApply> {

    /**
     * 创建提现申请
     */
    int create(UmsShopWithdrawApply apply);

    /**
     * 审核提现申请
     */
    int audit(Long id, Integer status, String rejectReason, String auditRemark);

    /**
     * 执行提现(转账)
     */
    int transfer(Long id, String transferRemark);

    /**
     * 获取提现详情
     */
    UmsShopWithdrawApply getDetail(Long id);

    /**
     * 分页查询提现记录
     */
    List<UmsShopWithdrawApply> list(Long shopId, Integer applyStatus, Integer pageNum, Integer pageSize);

    /**
     * 获取店铺可提现金额
     */
    java.math.BigDecimal getAvailableAmount(Long shopId);
}
