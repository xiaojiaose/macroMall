package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.SmsFullReduce;
import com.macro.mall.service.SmsFullReduceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 满减满折活动Controller
 */
@Api(tags = "SmsFullReduceController", description = "商户端-满减满折活动管理")
@RestController
@RequestMapping("/fullReduce")
public class SmsFullReduceController {

    @Autowired
    private SmsFullReduceService fullReduceService;

    @ApiOperation(value = "创建活动", notes = "商家创建新的满减或满折活动")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody SmsFullReduce fullReduce) {
        int count = fullReduceService.create(fullReduce);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "更新活动", notes = "商家修改已有的满减 or 满折活动信息")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SmsFullReduce fullReduce) {
        int count = fullReduceService.update(fullReduce);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }

    @ApiOperation(value = "删除活动", notes = "根据ID删除指定的满减或满折活动")
    @PostMapping("/delete/{id}")
    public CommonResult<Integer> delete(@ApiParam("活动ID") @PathVariable Long id) {
        int count = fullReduceService.delete(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("删除失败");
    }

    @ApiOperation(value = "获取活动详情", notes = "根据ID获取满减或满折活动的详细信息")
    @GetMapping("/{id}")
    public CommonResult<SmsFullReduce> getDetail(@ApiParam("活动ID") @PathVariable Long id) {
        SmsFullReduce fullReduce = fullReduceService.getDetail(id);
        return CommonResult.success(fullReduce);
    }

    @ApiOperation(value = "分页查询活动", notes = "根据店铺ID、活动状态分页查询满减或满折活动列表")
    @GetMapping("/list")
    public CommonResult<List<SmsFullReduce>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("活动状态：0->下线；1->上线") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<SmsFullReduce> list = fullReduceService.list(shopId, status, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "更新活动状态", notes = "修改满减或满折活动的上架/下架状态")
    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(
            @ApiParam("活动ID") @RequestParam Long id,
            @ApiParam("活动状态：0->下线；1->上线") @RequestParam Integer status) {
        int count = fullReduceService.updateStatus(id, status);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }
}
