package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsShopReview;
import com.macro.mall.service.UmsShopReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 店铺评价Controller
 */
@Api(tags = "UmsShopReviewController", description = "商户端-店铺评价管理")
@RestController
@RequestMapping("/shopReview")
public class UmsShopReviewController {

    @Autowired
    private UmsShopReviewService reviewService;

    @ApiOperation(value = "创建店铺评价", notes = "用户或系统创建店铺评价")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody UmsShopReview review) {
        int count = reviewService.create(review);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "获取评价详情", notes = "根据ID获取店铺评价的详细信息")
    @GetMapping("/{id}")
    public CommonResult<UmsShopReview> getDetail(@ApiParam("评价ID") @PathVariable Long id) {
        UmsShopReview review = reviewService.getDetail(id);
        return CommonResult.success(review);
    }

    @ApiOperation(value = "分页查询店铺评价", notes = "根据店铺ID、评分、显示状态分页查询评价列表")
    @GetMapping("/list")
    public CommonResult<List<UmsShopReview>> list(
            @ApiParam("店铺ID") @RequestParam(required = false) Long shopId,
            @ApiParam("评分") @RequestParam(required = false) Integer score,
            @ApiParam("是否显示") @RequestParam(required = false) Integer isShow,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<UmsShopReview> list = reviewService.list(shopId, score, isShow, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "商家回复评价", notes = "商家对用户的店铺评价进行回复")
    @PostMapping("/reply/{id}")
    public CommonResult<Integer> reply(
            @ApiParam("评价ID") @PathVariable Long id,
            @ApiParam("回复内容") @RequestParam String replyContent) {
        int count = reviewService.reply(id, replyContent);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("回复失败");
    }

    @ApiOperation(value = "显示/隐藏评价", notes = "修改评价的显示状态")
    @PostMapping("/updateShowStatus")
    public CommonResult<Integer> updateShowStatus(
            @ApiParam("评价ID") @RequestParam Long id,
            @ApiParam("是否显示：0->不显示；1->显示") @RequestParam Integer isShow) {
        int count = reviewService.updateShowStatus(id, isShow);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("更新失败");
    }
}
