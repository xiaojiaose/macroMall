package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 满减满折活动实体
 */
@Data
@ApiModel(value = "SmsFullReduce", description = "满减满折活动")
@TableName("sms_full_reduce")
public class SmsFullReduce implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "活动名称")
    private String name;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "类型: 1-满减, 2-满折")
    private Integer type;

    @ApiModelProperty(value = "满减门槛金额")
    private BigDecimal meetAmount;

    @ApiModelProperty(value = "减金额")
    private BigDecimal reduceAmount;

    @ApiModelProperty(value = "折扣率(1-100)")
    private BigDecimal discountRate;

    @ApiModelProperty(value = "适用商品ID,多个逗号分隔")
    private String productIds;

    @ApiModelProperty(value = "适用分类ID,多个逗号分隔")
    private String productCategoryIds;

    @ApiModelProperty(value = "状态: 0-未开始, 1-进行中, 2-已结束, 3-已关闭")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
