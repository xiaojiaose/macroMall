package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsShopBanner;
import com.macro.mall.service.UmsShopBannerService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 店铺轮播图Controller
 */
@Api(tags = "UmsShopBannerController", description = "商户端-店铺轮播图管理")
@RestController
@RequestMapping("/shopBanner")
public class UmsShopBannerController {

    @Autowired
    private UmsShopBannerService bannerService;

    @ApiOperation(value = "创建轮播图", notes = "商家为自己的店铺添加轮播图")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody UmsShopBanner banner) {
        int count = bannerService.create(banner);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "更新轮播图", notes = "商家修改已有的店铺轮播图信息")
    @PostMapping("/update")
    public CommonResult<Integer> update(@RequestBody UmsShopBanner banner) {
        int count = bannerService.update(banner);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }

    @ApiOperation(value = "删除轮播图", notes = "根据ID删除指定的店铺轮播图")
    @PostMapping("/delete/{id}")
    public CommonResult<Integer> delete(@ApiParam("轮播图ID") @PathVariable Long id) {
        int count = bannerService.delete(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("删除失败");
    }

    @ApiOperation(value = "获取轮播图详情", notes = "根据ID获取店铺轮播图的详细信息")
    @GetMapping("/{id}")
    public CommonResult<UmsShopBanner> getDetail(@ApiParam("轮播图ID") @PathVariable Long id) {
        UmsShopBanner banner = bannerService.getDetail(id);
        return CommonResult.success(banner);
    }

    @ApiOperation(value = "分页查询轮播图列表", notes = "根据店铺ID、状态分页查询店铺轮播图列表")
    @GetMapping("/list")
    public CommonResult<List<UmsShopBanner>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("状态：0->禁用；1->启用") @RequestParam(required = false) Integer status,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<UmsShopBanner> list = bannerService.list(shopId, status, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "更新轮播图状态", notes = "修改店铺轮播图的启用/禁用状态")
    @PostMapping("/updateStatus")
    public CommonResult<Integer> updateStatus(
            @ApiParam("轮播图ID") @RequestParam Long id,
            @ApiParam("状态：0->禁用；1->启用") @RequestParam Integer status) {
        int count = bannerService.updateStatus(id, status);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }
}
