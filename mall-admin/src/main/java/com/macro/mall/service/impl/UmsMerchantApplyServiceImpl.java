package com.macro.mall.service.impl;

import cn.hutool.core.util.StrUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.macro.mall.common.exception.Asserts;
import com.macro.mall.dto.UmsAdminParam;
import com.macro.mall.mapper.UmsMerchantApplyMapper;
import com.macro.mall.mapper.UmsShopMapper;
import com.macro.mall.model.*;
import com.macro.mall.service.UmsAdminService;
import com.macro.mall.service.UmsMerchantApplyService;
import com.macro.mall.service.UmsShopLogService;
import com.macro.mall.service.UmsShopService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 商户入驻申请Service实现
 * Created by macro on 2026/3/2.
 */
@Service
public class UmsMerchantApplyServiceImpl implements UmsMerchantApplyService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(UmsMerchantApplyServiceImpl.class);
    
    @Autowired
    private UmsMerchantApplyMapper merchantApplyMapper;
    
    @Autowired
    private UmsShopMapper shopMapper;
    
    @Autowired
    private UmsShopService shopService;
    
    @Autowired
    private UmsShopLogService shopLogService;
    
    @Autowired
    private UmsAdminService adminService;

    @Override
    @Transactional
    public UmsMerchantApply apply(UmsMerchantApply apply) {
        // 检查店铺编码是否已存在
        if (shopService.getByShopCode(apply.getShopCode()) != null) {
            Asserts.fail("店铺编码已存在");
        }
        
        // 生成申请编号
        String applyNo = "MA" + System.currentTimeMillis();
        apply.setApplyNo(applyNo);
        apply.setApplyStatus(0); // 待审核
        apply.setCreateTime(new Date());
        
        merchantApplyMapper.insert(apply);
        
        // 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(null);
        log.setShopName(apply.getShopName());
        log.setOperateType("apply");
        log.setOperateStatus(1);
        log.setOperateDetail("提交入驻申请");
        log.setCreateTime(new Date());
        shopLogService.create(log);
        
        return apply;
    }

    @Override
    public PageInfo<UmsMerchantApply> list(Integer status, String shopName, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        UmsMerchantApplyExample example = new UmsMerchantApplyExample();
        UmsMerchantApplyExample.Criteria criteria = example.createCriteria();
        
        if (status != null) {
            criteria.andApplyStatusEqualTo(status);
        }
        if (StrUtil.isNotEmpty(shopName)) {
            criteria.andShopNameLike("%" + shopName + "%");
        }
        example.setOrderByClause("create_time desc");
        
        List<UmsMerchantApply> list = merchantApplyMapper.selectByExample(example);
        return new PageInfo<>(list);
    }

    @Override
    public UmsMerchantApply getItem(Long id) {
        return merchantApplyMapper.selectByPrimaryKey(id);
    }

    @Override
    @Transactional
    public UmsShop approve(Long id, String remark) {
        UmsMerchantApply apply = merchantApplyMapper.selectByPrimaryKey(id);
        if (apply == null) {
            Asserts.fail("申请不存在");
        }
        if (apply.getApplyStatus() != 0) {
            Asserts.fail("申请状态不正确");
        }
        
        // 1. 创建店铺
        UmsShop shop = new UmsShop();
        BeanUtils.copyProperties(apply, shop);
        shop.setShopStatus(1); // 营业
        shop.setAccountStatus(1); // 启用
        shop.setFrozenAmount(BigDecimal.ZERO);
        shop.setCommissionRate(BigDecimal.valueOf(5)); // 默认5%抽成
        shop.setSettlementCycle(7); // 默认7天结算
        shop.setShopLevel(1); // 普通店铺
        shop.setOpenTime(new Date());
        shop.setCreateTime(new Date());
        shop.setUpdateTime(new Date());
        shopMapper.insert(shop);
        
        // 2. 创建商户管理员账号
        UmsAdminParam adminParam = new UmsAdminParam();
        adminParam.setUsername(apply.getShopCode() + "_admin");
        adminParam.setPassword("shop123456"); // 默认密码
        adminParam.setNickName(apply.getApplierName());
        adminParam.setEmail(apply.getApplierEmail());
        adminParam.setIcon(apply.getIdCardFront());
        
        UmsAdmin admin = adminService.register(adminParam);
        
        // 3. 更新admin的shopId
        UmsAdmin updateAdmin = new UmsAdmin();
        updateAdmin.setId(admin.getId());
        updateAdmin.setShopId(shop.getId());
        adminService.update(admin.getId(), updateAdmin);
        
        // 4. 分配商户角色(ROLE_MERCHANT_ADMIN = 10)
        adminService.updateRole(admin.getId(), Collections.singletonList(10L));
        
        // 5. 更新申请状态
        apply.setApplyStatus(1); // 审核通过
        apply.setShopId(shop.getId());
        apply.setAdminUserId(admin.getId());
        apply.setAuditTime(new Date());
        apply.setAuditRemark(remark);
        apply.setUpdateTime(new Date());
        merchantApplyMapper.updateByPrimaryKey(apply);
        
        // 6. 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(shop.getId());
        log.setShopName(shop.getShopName());
        log.setOperateType("approve");
        log.setOperateStatus(1);
        log.setOperateDetail("审核通过" + (StrUtil.isNotEmpty(remark) ? ": " + remark : ""));
        log.setCreateTime(new Date());
        shopLogService.create(log);
        
        return shop;
    }

    @Override
    @Transactional
    public void reject(Long id, String reason, String remark) {
        UmsMerchantApply apply = merchantApplyMapper.selectByPrimaryKey(id);
        if (apply == null) {
            Asserts.fail("申请不存在");
        }
        if (apply.getApplyStatus() != 0) {
            Asserts.fail("申请状态不正确");
        }
        
        apply.setApplyStatus(2); // 审核拒绝
        apply.setRejectReason(reason);
        apply.setAuditTime(new Date());
        apply.setAuditRemark(remark);
        apply.setUpdateTime(new Date());
        merchantApplyMapper.updateByPrimaryKey(apply);
        
        // 记录日志
        UmsShopLog log = new UmsShopLog();
        log.setShopId(null);
        log.setShopName(apply.getShopName());
        log.setOperateType("reject");
        log.setOperateStatus(1);
        log.setOperateDetail("审核拒绝: " + reason + (StrUtil.isNotEmpty(remark) ? ", 备注: " + remark : ""));
        log.setCreateTime(new Date());
        shopLogService.create(log);
    }

    @Override
    @Transactional
    public void withdraw(Long id) {
        UmsMerchantApply apply = merchantApplyMapper.selectByPrimaryKey(id);
        if (apply == null) {
            Asserts.fail("申请不存在");
        }
        if (apply.getApplyStatus() != 0) {
            Asserts.fail("只能撤回待审核的申请");
        }
        
        apply.setApplyStatus(3); // 已撤回
        apply.setUpdateTime(new Date());
        merchantApplyMapper.updateByPrimaryKey(apply);
    }

    @Override
    public UmsMerchantApply getByApplyNo(String applyNo) {
        UmsMerchantApplyExample example = new UmsMerchantApplyExample();
        example.createCriteria().andApplyNoEqualTo(applyNo);
        List<UmsMerchantApply> list = merchantApplyMapper.selectByExample(example);
        return list.isEmpty() ? null : list.get(0);
    }
}
