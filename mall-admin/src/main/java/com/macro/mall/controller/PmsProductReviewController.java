package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.PmsProductReview;
import com.macro.mall.service.PmsProductReviewService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品评价Controller
 */
@Api(tags = "PmsProductReviewController", description = "商户端-商品评价管理")
@RestController
@RequestMapping("/productReview")
public class PmsProductReviewController {

    @Autowired
    private PmsProductReviewService reviewService;

    @ApiOperation(value = "创建评价", notes = "用户或系统创建商品评价")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody PmsProductReview review) {
        int count = reviewService.create(review);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "删除评价", notes = "根据ID删除指定的商品评价")
    @PostMapping("/delete/{id}")
    public CommonResult<Integer> delete(@ApiParam("评价ID") @PathVariable Long id) {
        int count = reviewService.delete(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("删除失败");
    }

    @ApiOperation(value = "获取评价详情", notes = "根据ID获取商品评价的详细信息")
    @GetMapping("/{id}")
    public CommonResult<PmsProductReview> getDetail(@ApiParam("评价ID") @PathVariable Long id) {
        PmsProductReview review = reviewService.getDetail(id);
        return CommonResult.success(review);
    }

    @ApiOperation(value = "分页查询评价", notes = "根据商品ID、评分、显示状态分页查询评价列表")
    @GetMapping("/list")
    public CommonResult<List<PmsProductReview>> list(
            @ApiParam("商品ID") @RequestParam(required = false) Long productId,
            @ApiParam("星级评分") @RequestParam(required = false) Integer starScore,
            @ApiParam("是否显示") @RequestParam(required = false) Integer isShow,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<PmsProductReview> list = reviewService.list(productId, starScore, isShow, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "商家回复评价", notes = "商家对用户的商品评价进行回复")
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
