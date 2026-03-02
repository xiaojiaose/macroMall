package com.macro.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 店铺资金概览DTO
 */
@Data
@ApiModel(value = "UmsShopAccountOverviewDTO", description = "店铺资金概览")
public class UmsShopAccountOverviewDTO {

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "账户余额")
    private BigDecimal balance;

    @ApiModelProperty(value = "冻结金额")
    private BigDecimal frozenBalance;

    @ApiModelProperty(value = "可提现金额")
    private BigDecimal availableAmount;

    @ApiModelProperty(value = "待结算金额")
    private BigDecimal pendingAmount;

    @ApiModelProperty(value = "今日收入")
    private BigDecimal todayIncome;

    @ApiModelProperty(value = "今日订单数")
    private Integer todayOrderCount;

    @ApiModelProperty(value = "本月收入")
    private BigDecimal monthIncome;

    @ApiModelProperty(value = "本月订单数")
    private Integer monthOrderCount;

    @ApiModelProperty(value = "待处理提现申请数")
    private Integer pendingWithdrawCount;
}
