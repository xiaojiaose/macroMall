package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 店铺评价统计实体
 */
@Data
@ApiModel(value = "UmsShopReviewStats", description = "店铺评价统计")
public class UmsShopReviewStats implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "评价总数")
    private Integer totalCount;

    @ApiModelProperty(value = "好评数")
    private Integer goodCount;

    @ApiModelProperty(value = "中评数")
    private Integer middleCount;

    @ApiModelProperty(value = "差评数")
    private Integer badCount;

    @ApiModelProperty(value = "总评分")
    private BigDecimal totalScore;

    @ApiModelProperty(value = "描述评分")
    private BigDecimal descriptionScore;

    @ApiModelProperty(value = "服务评分")
    private BigDecimal serviceScore;

    @ApiModelProperty(value = "物流评分")
    private BigDecimal logisticsScore;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
