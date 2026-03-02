package com.macro.mall.controller;

import com.macro.mall.common.api.CommonResult;
import com.macro.mall.model.UmsShopMessage;
import com.macro.mall.service.UmsShopMessageService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户通知Controller
 */
@Api(tags = "UmsShopMessageController", description = "商户端-商户通知管理")
@RestController
@RequestMapping("/shopMessage")
public class UmsShopMessageController {

    @Autowired
    private UmsShopMessageService messageService;

    @ApiOperation(value = "创建消息通知", notes = "系统或管理员向商户发送通知消息")
    @PostMapping("/create")
    public CommonResult<Integer> create(@RequestBody UmsShopMessage message) {
        int count = messageService.create(message);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("创建失败");
    }

    @ApiOperation(value = "标记已读", notes = "商户将指定的通知消息标记为已读状态")
    @PostMapping("/markRead/{id}")
    public CommonResult<Integer> markRead(@ApiParam("消息ID") @PathVariable Long id) {
        int count = messageService.markRead(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("标记失败");
    }

    @ApiOperation(value = "标记全部已读", notes = "商户将该店铺下的所有通知消息标记为已读")
    @PostMapping("/markAllRead")
    public CommonResult<Integer> markAllRead(@ApiParam("店铺ID") @RequestParam Long shopId) {
        int count = messageService.markAllRead(shopId);
        return CommonResult.success(count);
    }

    @ApiOperation(value = "删除消息", notes = "根据ID删除指定的通知消息")
    @PostMapping("/delete/{id}")
    public CommonResult<Integer> delete(@ApiParam("消息ID") @PathVariable Long id) {
        int count = messageService.delete(id);
        if (count > 0) {
            return CommonResult.success(count);
        }
        return CommonResult.failed("删除失败");
    }

    @ApiOperation(value = "获取消息详情", notes = "根据ID获取通知消息的详细内容")
    @GetMapping("/{id}")
    public CommonResult<UmsShopMessage> getDetail(@ApiParam("消息ID") @PathVariable Long id) {
        UmsShopMessage message = messageService.getDetail(id);
        return CommonResult.success(message);
    }

    @ApiOperation(value = "分页查询消息列表", notes = "根据店铺ID、消息类型、阅读状态分页查询通知消息列表")
    @GetMapping("/list")
    public CommonResult<List<UmsShopMessage>> list(
            @ApiParam("店铺ID") @RequestParam Long shopId,
            @ApiParam("消息类型") @RequestParam(required = false) String messageType,
            @ApiParam("阅读状态：0->未读；1->已读") @RequestParam(required = false) Integer isRead,
            @ApiParam("页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @ApiParam("每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        List<UmsShopMessage> list = messageService.list(shopId, messageType, isRead, pageNum, pageSize);
        return CommonResult.success(list);
    }

    @ApiOperation(value = "获取未读数量", notes = "获取指定店铺当前未读的通知消息总数")
    @GetMapping("/unreadCount")
    public CommonResult<Integer> getUnreadCount(@ApiParam("店铺ID") @RequestParam Long shopId) {
        int count = messageService.getUnreadCount(shopId);
        return CommonResult.success(count);
    }
}
