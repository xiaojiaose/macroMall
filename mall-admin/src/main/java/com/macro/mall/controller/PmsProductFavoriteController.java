package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.PmsProductFavorite;
import com.macro.mall.service.PmsProductFavoriteService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品收藏Controller
 */
@Api(tags = "PmsProductFavoriteController", description = "商户端-商品收藏管理")
@RestController
@RequestMapping("/productFavorite")
public class PmsProductFavoriteController {

    @Autowired
    private PmsProductFavoriteService favoriteService;

    @ApiOperation(value = "添加收藏", notes = "用户将商品添加到收藏夹")
    @PostMapping("/add")
    public CommonResult<Integer> add(@ApiParam("商品ID") @RequestParam Long productId) {
        int count = favoriteService.add(productId);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("收藏失败");
    }

    @ApiOperation(value = "取消收藏", notes = "用户将商品从收藏夹移除")
    @PostMapping("/cancel")
    public CommonResult<Integer> cancel(@ApiParam("商品ID") @RequestParam Long productId) {
        int count = favoriteService.cancel(productId);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("取消失败");
    }

    @ApiOperation(value = "检查是否收藏", notes = "检查当前用户是否已收藏该商品")
    @GetMapping("/check")
    public CommonResult<Boolean> checkFavorite(@ApiParam("商品ID") @RequestParam Long productId) {
        boolean result = favoriteService.checkFavorite(productId);
        return CommonResult.success(result);
    }

    @ApiOperation(value = "获取收藏列表", notes = "分页获取用户的商品收藏列表")
    @GetMapping("/list")
    public CommonResult<List<PmsProductFavorite>> list(
            @ApiParam("会员ID") @RequestParam(required = false) Long memberId,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<PmsProductFavorite> list = favoriteService.list(memberId, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "获取收藏数量", notes = "获取用户的商品收藏总数")
    @GetMapping("/count")
    public CommonResult<Integer> getCount(@ApiParam("会员ID") @RequestParam Long memberId) {
        int count = favoriteService.getCount(memberId);
        return CommonResult.success(count);
    }
}
