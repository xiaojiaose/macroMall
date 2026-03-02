package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 优惠券使用记录实体
 */
@Data
@ApiModel(value = "SmsCouponUseRecord", description = "优惠券使用记录")
public class SmsCouponUseRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "优惠券ID")
    private Long couponId;

    @ApiModelProperty(value = "店铺ID(冗余)")
    private Long shopId;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "使用状态: 0-未使用, 1-已使用, 2-已过期")
    private Integer useStatus;

    @ApiModelProperty(value = "使用时间")
    private Date useTime;

    @ApiModelProperty(value = "关联订单ID")
    private Long orderIdUsed;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
