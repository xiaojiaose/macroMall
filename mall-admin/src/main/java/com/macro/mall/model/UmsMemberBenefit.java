package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 会员权益实体
 */
@Data
@ApiModel(value = "UmsMemberBenefit", description = "会员权益")
public class UmsMemberBenefit implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "权益名称")
    private String name;

    @ApiModelProperty(value = "权益类型: discount-折扣, coupon-优惠券, freight-免运费, point-积分, gift-礼品")
    private String benefitType;

    @ApiModelProperty(value = "权益值(JSON)")
    private String benefitValue;

    @ApiModelProperty(value = "适用等级ID,多个逗号分隔")
    private String levelIds;

    @ApiModelProperty(value = "状态: 0-禁用, 1-启用")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
