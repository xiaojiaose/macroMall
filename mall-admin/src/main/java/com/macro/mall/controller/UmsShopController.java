package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.common.util.ShopContextHolder;
import com.macro.mall.model.UmsMerchantApply;
import com.macro.mall.model.UmsShop;
import com.macro.mall.service.UmsMerchantApplyService;
import com.macro.mall.service.UmsShopService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺管理Controller(商户端)
 * Created by macro on 2026/3/2.
 */
@RestController
@Api(tags = "UmsShopController")
@Tag(name = "UmsShopController", description = "店铺管理(商户端)")
@RequestMapping("/shop")
public class UmsShopController {
    
    @Autowired
    private UmsMerchantApplyService merchantApplyService;
    
    @Autowired
    private UmsShopService shopService;

    @ApiOperation("提交入驻申请")
    @PostMapping("/apply")
    public CommonResult<UmsMerchantApply> apply(@RequestBody UmsMerchantApply apply) {
        UmsMerchantApply result = merchantApplyService.apply(apply);
        return CommonResult.success(result);
    }

    @ApiOperation("获取我的店铺信息")
    @GetMapping("/my")
    public CommonResult<UmsShop> getMyShop() {
        UmsShop shop = shopService.getMyShop();
        return CommonResult.success(shop);
    }

    @ApiOperation("更新店铺信息")
    @PutMapping("/update")
    public CommonResult<Void> update(@RequestBody UmsShop shop) {
        // 商户只能修改自己的店铺
        Long currentShopId = ShopContextHolder.getShopId();
        if (currentShopId == null || !currentShopId.equals(shop.getId())) {
            return CommonResult.failed("无权限操作");
        }
        
        // 检查店铺状态
        UmsShop dbShop = shopService.getItem(shop.getId());
        if (dbShop == null) {
            return CommonResult.failed("店铺不存在");
        }
        if (dbShop.getShopStatus() != 1) {
            return CommonResult.failed("店铺状态不允许修改");
        }
        
        shopService.update(shop);
        return CommonResult.success(null);
    }

    @ApiOperation("查看申请状态")
    @GetMapping("/apply/status")
    public CommonResult<UmsMerchantApply> getApplyStatus(@ApiParam("申请编号") @RequestParam String applyNo) {
        UmsMerchantApply apply = merchantApplyService.getByApplyNo(applyNo);
        return CommonResult.success(apply);
    }

    @ApiOperation("撤回入驻申请")
    @PostMapping("/apply/withdraw/{id}")
    public CommonResult<Void> withdraw(@ApiParam("申请ID") @PathVariable Long id) {
        merchantApplyService.withdraw(id);
        return CommonResult.success(null);
    }
}
