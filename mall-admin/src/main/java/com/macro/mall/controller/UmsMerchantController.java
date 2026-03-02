package com.macro.mall.controller;

import com.github.pagehelper.PageInfo;
import com.macro.mall.common.api.CommonPage;
import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsMerchantApply;
import com.macro.mall.model.UmsShop;
import com.macro.mall.model.UmsShopLog;
import com.macro.mall.service.UmsMerchantApplyService;
import com.macro.mall.service.UmsShopLogService;
import com.macro.mall.service.UmsShopService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 商户管理Controller(平台端)
 * Created by macro on 2026/3/2.
 */
@RestController
@Api(tags = "UmsMerchantController")
@Tag(name = "UmsMerchantController", description = "商户管理(平台端)")
@RequestMapping("/merchant")
public class UmsMerchantController {
    
    @Autowired
    private UmsMerchantApplyService merchantApplyService;
    
    @Autowired
    private UmsShopService shopService;
    
    @Autowired
    private UmsShopLogService shopLogService;

    @ApiOperation("分页查询入驻申请列表")
    @GetMapping("/apply/list")
    public CommonResult<CommonPage<UmsMerchantApply>> list(
            @ApiParam("申请状态：0->待审核；1->已通过；2->已拒绝") @RequestParam(required = false) Integer status,
            @ApiParam("店铺名称关键字") @RequestParam(required = false) String shopName,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<UmsMerchantApply> pageInfo = merchantApplyService.list(status, shopName, pageNum, pageSize);
        return CommonResult.success(CommonPage.restPage(pageInfo));
    }

    @ApiOperation("获取入驻申请详情")
    @GetMapping("/apply/{id}")
    public CommonResult<UmsMerchantApply> getApplyItem(@ApiParam("申请ID") @PathVariable Long id) {
        UmsMerchantApply apply = merchantApplyService.getItem(id);
        return CommonResult.success(apply);
    }

    @ApiOperation("审核通过")
    @PostMapping("/apply/approve/{id}")
    public CommonResult<UmsShop> approve(
            @ApiParam("申请ID") @PathVariable Long id,
            @ApiParam("审核备注") @RequestParam(required = false) String remark) {
        UmsShop shop = merchantApplyService.approve(id, remark);
        return CommonResult.success(shop);
    }

    @ApiOperation("审核拒绝")
    @PostMapping("/apply/reject/{id}")
    public CommonResult<Void> reject(
            @ApiParam("申请ID") @PathVariable Long id,
            @ApiParam("拒绝原因") @RequestParam String reason,
            @ApiParam("审核备注") @RequestParam(required = false) String remark) {
        merchantApplyService.reject(id, reason, remark);
        return CommonResult.success(null);
    }

    @ApiOperation("分页查询店铺列表")
    @GetMapping("/shop/list")
    public CommonResult<CommonPage<UmsShop>> listShops(
            @ApiParam("店铺状态：0->已关闭；1->营业中；2->已冻结") @RequestParam(required = false) Integer status,
            @ApiParam("店铺名称关键字") @RequestParam(required = false) String shopName,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<UmsShop> pageInfo = shopService.list(status, shopName, pageNum, pageSize);
        return CommonResult.success(CommonPage.restPage(pageInfo));
    }

    @ApiOperation("获取店铺详情")
    @GetMapping("/shop/{id}")
    public CommonResult<UmsShop> getShopItem(@ApiParam("店铺ID") @PathVariable Long id) {
        UmsShop shop = shopService.getItem(id);
        return CommonResult.success(shop);
    }

    @ApiOperation("冻结店铺")
    @PostMapping("/shop/freeze/{id}")
    public CommonResult<Void> freeze(
            @ApiParam("店铺ID") @PathVariable Long id,
            @ApiParam("冻结原因") @RequestParam String reason) {
        shopService.freeze(id, reason);
        return CommonResult.success(null);
    }

    @ApiOperation("解冻店铺")
    @PostMapping("/shop/unfreeze/{id}")
    public CommonResult<Void> unfreeze(
            @ApiParam("店铺ID") @PathVariable Long id,
            @ApiParam("解冻备注") @RequestParam(required = false) String remark) {
        shopService.unfreeze(id, remark);
        return CommonResult.success(null);
    }

    @ApiOperation("关闭店铺")
    @PostMapping("/shop/close/{id}")
    public CommonResult<Void> close(
            @ApiParam("店铺ID") @PathVariable Long id,
            @ApiParam("关闭原因") @RequestParam String reason) {
        shopService.close(id, reason);
        return CommonResult.success(null);
    }

    @ApiOperation("重开店铺")
    @PostMapping("/shop/reopen/{id}")
    public CommonResult<Void> reopen(
            @ApiParam("店铺ID") @PathVariable Long id,
            @ApiParam("重开备注") @RequestParam(required = false) String remark) {
        shopService.reopen(id, remark);
        return CommonResult.success(null);
    }

    @ApiOperation("分页查询店铺操作日志")
    @GetMapping("/log/list")
    public CommonResult<CommonPage<UmsShopLog>> listLogs(
            @ApiParam("店铺ID") @RequestParam Long shopId,
            @ApiParam("操作类型") @RequestParam(required = false) String operateType,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<UmsShopLog> pageInfo = shopLogService.list(shopId, operateType, pageNum, pageSize);
        return CommonResult.success(CommonPage.restPage(pageInfo));
    }
}
