package com.macro.mall.service;

import com.macro.mall.model.UmsShopSettlementAccount;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 店铺结算账户Service
 */
public interface UmsShopSettlementAccountService extends IService<UmsShopSettlementAccount> {

    /**
     * 创建结算账户
     */
    int create(UmsShopSettlementAccount account);

    /**
     * 更新结算账户
     */
    int update(UmsShopSettlementAccount account);

    /**
     * 删除结算账户
     */
    int delete(Long id);

    /**
     * 获取账户详情
     */
    UmsShopSettlementAccount getDetail(Long id);

    /**
     * 获取店铺结算账户
     */
    UmsShopSettlementAccount getByShopId(Long shopId);

    /**
     * 设置默认账户
     */
    int setDefault(Long id, Long shopId);

    /**
     * 分页查询账户列表
     */
    List<UmsShopSettlementAccount> list(Long shopId, Integer status, Integer pageNum, Integer pageSize);
}
