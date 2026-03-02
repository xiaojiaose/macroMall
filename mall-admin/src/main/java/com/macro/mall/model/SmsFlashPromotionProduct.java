package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 限时商品实体
 */
@Data
@ApiModel(value = "SmsFlashPromotionProduct", description = "限时商品")
public class SmsFlashPromotionProduct implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "限时活动ID")
    private Long flashPromotionId;

    @ApiModelProperty(value = "场次ID")
    private Long flashPromotionSessionId;

    @ApiModelProperty(value = "限时抢购价格")
    private java.math.BigDecimal flashPromotionPrice;

    @ApiModelProperty(value = "限购数量")
    private Integer flashPromotionCount;

    @ApiModelProperty(value = "每人限购数量")
    private Integer flashPromotionLimit;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
