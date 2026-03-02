package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.SmsGroupActivity;
import com.macro.mall.service.SmsGroupActivityService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 拼团活动Controller
 */
@Api(tags = "SmsGroupActivityController", description = "商户端-拼团活动管理")
@RestController
@RequestMapping("/groupActivity")
public class SmsGroupActivityController {

    @Autowired
    private SmsGroupActivityService activityService;

    @ApiOperation(value = "创建拼团活动", notes = "商家创建新的拼团活动")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody SmsGroupActivity activity) {
        int count = activityService.create(activity);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "更新拼团活动", notes = "商家修改已有的拼团活动信息")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody SmsGroupActivity activity) {
        int count = activityService.update(activity);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }

    @ApiOperation(value = "删除拼团活动", notes = "根据ID删除指定的拼团活动")
    @PostMapping("/delete/{id}")
    public CommonResult<Integer> delete(@ApiParam("活动ID") @PathVariable Long id) {
        int count = activityService.delete(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("删除失败");
    }

    @ApiOperation(value = "获取活动详情", notes = "根据ID获取拼团活动的详细信息")
    @GetMapping("/{id}")
    public CommonResult<SmsGroupActivity> getDetail(@ApiParam("活动ID") @PathVariable Long id) {
        SmsGroupActivity activity = activityService.getDetail(id);
        return CommonResult.success(activity);
    }

    @ApiOperation(value = "分页查询活动", notes = "根据店铺ID、活动状态分页查询拼团活动列表")
    @GetMapping("/list")
    public CommonResult<List<SmsGroupActivity>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("活动状态：0->下线；1->上线") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<SmsGroupActivity> list = activityService.list(shopId, status, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "更新活动状态", notes = "修改拼团活动的上架/下架状态")
    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(
            @ApiParam("活动ID") @RequestParam Long id,
            @ApiParam("活动状态：0->下线；1->上线") @RequestParam Integer status) {
        int count = activityService.updateStatus(id, status);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }
}
