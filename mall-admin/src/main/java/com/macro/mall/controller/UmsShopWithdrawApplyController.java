package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsShopWithdrawApply;
import com.macro.mall.service.UmsShopWithdrawApplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 提现申请Controller
 */
@Api(tags = "UmsShopWithdrawApplyController", description = "商户端-提现申请管理")
@RestController
@RequestMapping("/withdrawApply")
public class UmsShopWithdrawApplyController {

    @Autowired
    private UmsShopWithdrawApplyService withdrawApplyService;

    @ApiOperation(value = "创建提现申请", notes = "商家提交提现申请")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody UmsShopWithdrawApply apply) {
        int count = withdrawApplyService.create(apply);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "审核提现申请", notes = "平台管理员审核商家的提现申请")
    @PostMapping("/audit")
    public CommonResult<Integer> audit(
            @ApiParam("申请ID") @RequestParam Long id,
            @ApiParam("审核状态：1->通过；2->拒绝") @RequestParam Integer status,
            @ApiParam("拒绝原因") @RequestParam(required = false) String rejectReason,
            @ApiParam("审核备注") @RequestParam(required = false) String auditRemark) {
        int count = withdrawApplyService.audit(id, status, rejectReason, auditRemark);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("审核失败");
    }

    @ApiOperation(value = "执行提现(转账)", notes = "平台管理员执行转账操作")
    @PostMapping("/transfer")
    public CommonResult<Integer> transfer(
            @ApiParam("申请ID") @RequestParam Long id,
            @ApiParam("转账备注") @RequestParam(required = false) String transferRemark) {
        int count = withdrawApplyService.transfer(id, transferRemark);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("转账失败");
    }

    @ApiOperation(value = "获取提现详情", notes = "根据ID获取提现申请的详细信息")
    @GetMapping("/{id}")
    public CommonResult<UmsShopWithdrawApply> getDetail(@ApiParam("申请ID") @PathVariable Long id) {
        UmsShopWithdrawApply apply = withdrawApplyService.getDetail(id);
        return CommonResult.success(apply);
    }

    @ApiOperation(value = "分页查询提现记录", notes = "根据店铺ID、申请状态分页查询提现申请列表")
    @GetMapping("/list")
    public CommonResult<List<UmsShopWithdrawApply>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("申请状态：0->待审核；1->审核通过；2->审核拒绝；3->提现成功；4->提现失败") @RequestParam(required = false) Integer applyStatus,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<UmsShopWithdrawApply> list = withdrawApplyService.list(shopId, applyStatus, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "获取可提现金额", notes = "获取指定店铺当前可提现的余额")
    @GetMapping("/availableAmount")
    public CommonResult<BigDecimal> getAvailableAmount(@ApiParam("店铺ID") @RequestParam Long shopId) {
        BigDecimal amount = withdrawApplyService.getAvailableAmount(shopId);
        return CommonResult.success(amount);
    }
}
