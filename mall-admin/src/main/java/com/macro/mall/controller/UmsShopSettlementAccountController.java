package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsShopSettlementAccount;
import com.macro.mall.service.UmsShopSettlementAccountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 店铺结算账户Controller
 */
@Api(tags = "UmsShopSettlementAccountController", description = "商户端-店铺结算账户管理")
@RestController
@RequestMapping("/settlementAccount")
public class UmsShopSettlementAccountController {

    @Autowired
    private UmsShopSettlementAccountService accountService;

    @ApiOperation(value = "创建结算账户", notes = "商家添加新的结算账户（银行卡、支付宝等）")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody UmsShopSettlementAccount account) {
        int count = accountService.create(account);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "更新结算账户", notes = "商家修改已有的结算账户信息")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody UmsShopSettlementAccount account) {
        int count = accountService.update(account);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }

    @ApiOperation(value = "删除结算账户", notes = "根据ID删除指定的结算账户")
    @PostMapping("/delete/{id}")
    public CommonResult<Integer> delete(@ApiParam("账户ID") @PathVariable Long id) {
        int count = accountService.delete(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("删除失败");
    }

    @ApiOperation(value = "获取账户详情", notes = "根据ID获取结算账户的详细信息")
    @GetMapping("/{id}")
    public CommonResult<UmsShopSettlementAccount> getDetail(@ApiParam("账户ID") @PathVariable Long id) {
        UmsShopSettlementAccount account = accountService.getDetail(id);
        return CommonResult.success(account);
    }

    @ApiOperation(value = "获取店铺默认结算账户", notes = "获取指定店铺当前设定的默认结算账户")
    @GetMapping("/default")
    public CommonResult<UmsShopSettlementAccount> getByShopId(@ApiParam("店铺ID") @RequestParam Long shopId) {
        UmsShopSettlementAccount account = accountService.getByShopId(shopId);
        return CommonResult.success(account);
    }

    @ApiOperation(value = "设置默认账户", notes = "将指定的结算账户设为该店铺的默认账户")
    @PostMapping("/setDefault")
    public CommonResult<Integer> setDefault(
            @ApiParam("账户ID") @RequestParam Long id,
            @ApiParam("店铺ID") @RequestParam Long shopId) {
        int count = accountService.setDefault(id, shopId);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("设置失败");
    }

    @ApiOperation(value = "分页查询账户列表", notes = "根据店铺ID、账户状态分页查询结算账户列表")
    @GetMapping("/list")
    public CommonResult<List<UmsShopSettlementAccount>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("账户状态：0->禁用；1->启用") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<UmsShopSettlementAccount> list = accountService.list(shopId, status, pageNum, pageSize);
        return CommonResult.success(list);
    }
}
