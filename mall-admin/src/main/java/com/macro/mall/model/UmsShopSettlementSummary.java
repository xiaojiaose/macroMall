package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 店铺结算汇总实体
 */
@Data
@ApiModel(value = "UmsShopSettlementSummary", description = "店铺结算汇总")
@TableName("ums_shop_settlement_summary")
public class UmsShopSettlementSummary implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "结算周期(如: 2024-01)")
    private String settlementPeriod;

    @ApiModelProperty(value = "订单数")
    private Integer orderCount;

    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "抽成金额")
    private BigDecimal commissionAmount;

    @ApiModelProperty(value = "退款金额")
    private BigDecimal refundAmount;

    @ApiModelProperty(value = "结算金额")
    private BigDecimal settlementAmount;

    @ApiModelProperty(value = "已提现金额")
    private BigDecimal withdrawAmount;

    @ApiModelProperty(value = "待结算金额")
    private BigDecimal pendingAmount;

    @ApiModelProperty(value = "结算状态: 0-待结算, 1-已结算")
    private Integer settlementStatus;

    @ApiModelProperty(value = "结算时间")
    private Date settlementTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
