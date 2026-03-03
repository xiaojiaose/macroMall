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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
public class UmsMerchantApplyServiceImpl extends ServiceImpl<UmsMerchantApplyMapper, UmsMerchantApply> implements UmsMerchantApplyService {
    
    private static final Logger LOGGER = LoggerFactory.getLogger(UmsMerchantApplyServiceImpl.class);
    
    
    
    @Autowired
    private UmsShopMapper shopMapper;
    
    @Autowired
    private UmsShopService shopService;
    
    @Autowired
    private UmsShopLogService shopLogService;
    
    @Autowired
    private UmsAdminService adminService;

    @Autowired
    private UmsMerchantApplyMapper merchantApplyMapper;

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
        
        this.save(apply);
        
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
        // Build dynamic query using MyBatis-Plus wrapper
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UmsMerchantApply> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (status != null) {
            wrapper.eq("apply_status", status);
        }
        if (StrUtil.isNotEmpty(shopName)) {
            wrapper.like("shop_name", "%" + shopName + "%");
        }
        wrapper.orderByDesc("create_time");
        List<UmsMerchantApply> list = merchantApplyMapper.selectList(wrapper);
        return new PageInfo<>(list);
    }

    @Override
    public UmsMerchantApply getItem(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional
    public UmsShop approve(Long id, String remark) {
        UmsMerchantApply apply = this.getById(id);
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
        shop.setCommissionRate(BigDecimal.valueOf(5));
        shop.setSettlementCycle(7);
        shop.setShopLevel(1);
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
        this.updateById(apply);
        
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
        UmsMerchantApply apply = this.getById(id);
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
        this.updateById(apply);
        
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
        UmsMerchantApply apply = this.getById(id);
        if (apply == null) {
            Asserts.fail("申请不存在");
        }
        if (apply.getApplyStatus() != 0) {
            Asserts.fail("只能撤回待审核的申请");
        }
        
        apply.setApplyStatus(3); // 已撤回
        apply.setUpdateTime(new Date());
        this.updateById(apply);
    }

    @Override
    public UmsMerchantApply getByApplyNo(String applyNo) {
        QueryWrapper<UmsMerchantApply> wrapper = new QueryWrapper<>();
        wrapper.eq("apply_no", applyNo);
        List<UmsMerchantApply> list = merchantApplyMapper.selectList(wrapper);
        return list.isEmpty() ? null : list.get(0);
    }
}
