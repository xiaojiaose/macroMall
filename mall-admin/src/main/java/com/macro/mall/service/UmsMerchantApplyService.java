package com.macro.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;

import com.github.pagehelper.PageInfo;
import com.macro.mall.model.UmsMerchantApply;
import com.macro.mall.model.UmsShop;

/**
 * 商户入驻申请Service
 * Created by macro on 2026/3/2.
 */
public interface UmsMerchantApplyService extends IService<UmsMerchantApply> {

    /**
     * 提交入驻申请
     */
    UmsMerchantApply apply(UmsMerchantApply apply);

    /**
     * 分页查询申请列表
     */
    PageInfo<UmsMerchantApply> list(Integer status, String shopName, Integer pageNum, Integer pageSize);

    /**
     * 获取申请详情
     */
    UmsMerchantApply getItem(Long id);

    /**
     * 审核通过
     */
    UmsShop approve(Long id, String remark);

    /**
     * 审核拒绝
     */
    void reject(Long id, String reason, String remark);

    /**
     * 撤回申请
     */
    void withdraw(Long id);

    /**
     * 根据申请编号查询
     */
    UmsMerchantApply getByApplyNo(String applyNo);
}
