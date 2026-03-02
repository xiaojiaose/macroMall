package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 会员等级实体
 */
@Data
@ApiModel(value = "UmsMemberLevel", description = "会员等级")
public class UmsMemberLevel implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "等级名称")
    private String name;

    @ApiModelProperty(value = "成长值要求")
    private Integer growthPoint;

    @ApiModelProperty(value = "折扣(1-100)")
    private java.math.BigDecimal discount;

    @ApiModelProperty(value = "等级图标")
    private String icon;

    @ApiModelProperty(value = "生日礼包: 0-否, 1-是")
    private Integer birthdayGift;

    @ApiModelProperty(value = "优惠券数量")
    private Integer couponCount;

    @ApiModelProperty(value = "等级描述")
    private String description;

    @ApiModelProperty(value = "状态: 0-禁用, 1-启用")
    private Integer status;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
