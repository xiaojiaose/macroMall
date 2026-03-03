package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 店铺资金流水实体
 */
@Data
@ApiModel(value = "UmsShopAccountFlow", description = "店铺资金流水")
@TableName("ums_shop_account_flow")
public class UmsShopAccountFlow implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "流水类型: order_income-订单收入, order_refund-订单退款, withdraw_apply-提现申请, withdraw_success-提现成功, withdraw_fail-提现失败, commission-平台抽成, adjust-调整")
    private String flowType;

    @ApiModelProperty(value = "金额(正数增加,负数减少)")
    private BigDecimal amount;

    @ApiModelProperty(value = "变动后余额")
    private BigDecimal balance;

    @ApiModelProperty(value = "变动后冻结金额")
    private BigDecimal frozenBalance;

    @ApiModelProperty(value = "关联订单ID")
    private Long orderId;

    @ApiModelProperty(value = "关联提现ID")
    private Long withdrawId;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "操作人ID")
    private Long operatorId;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorName;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
