package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.OmsOrderSettlement;
import com.macro.mall.service.OmsOrderSettlementService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单结算Controller
 */
@Api(tags = "OmsOrderSettlementController", description = "商户端-订单结算管理")
@RestController
@RequestMapping("/orderSettlement")
public class OmsOrderSettlementController {

    @Autowired
    private OmsOrderSettlementService settlementService;

    @ApiOperation(value = "创建订单结算记录", notes = "系统自动或管理员手动创建订单结算记录")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody OmsOrderSettlement settlement) {
        int count = settlementService.create(settlement);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "更新结算记录", notes = "修改已有的订单结算记录信息")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody OmsOrderSettlement settlement) {
        int count = settlementService.update(settlement);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }

    @ApiOperation(value = "获取结算详情", notes = "根据ID获取订单结算记录的详细信息")
    @GetMapping("/{id}")
    public CommonResult<OmsOrderSettlement> getDetail(@ApiParam("结算ID") @PathVariable Long id) {
        OmsOrderSettlement settlement = settlementService.getDetail(id);
        return CommonResult.success(settlement);
    }

    @ApiOperation(value = "根据订单ID获取结算记录", notes = "根据订单ID查询对应的结算记录")
    @GetMapping("/byOrderId")
    public CommonResult<OmsOrderSettlement> getByOrderId(@ApiParam("订单ID") @RequestParam Long orderId) {
        OmsOrderSettlement settlement = settlementService.getByOrderId(orderId);
        return CommonResult.success(settlement);
    }

    @ApiOperation(value = "分页查询结算记录", notes = "根据店铺ID、结算状态分页查询订单结算记录列表")
    @GetMapping("/list")
    public CommonResult<List<OmsOrderSettlement>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("结算状态：0->未结算；1->已结算；2->已取消") @RequestParam(required = false) Integer settlementStatus,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<OmsOrderSettlement> list = settlementService.list(shopId, settlementStatus, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "执行结算(批量)", notes = "对选中的订单结算记录执行结算操作")
    @PostMapping("/settle")
    public CommonResult<Integer> settle(@ApiParam("结算ID数组") @RequestParam Long[] ids) {
        int count = settlementService.settle(ids);
        return CommonResult.success(count);
    }

    @ApiOperation(value = "取消结算", notes = "取消指定的订单结算记录")
    @PostMapping("/cancel/{id}")
    public CommonResult<Integer> cancel(@ApiParam("结算ID") @PathVariable Long id) {
        int count = settlementService.cancel(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("取消失败");
    }
}
