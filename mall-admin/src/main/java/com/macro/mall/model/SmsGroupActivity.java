package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 拼团活动实体
 */
@Data
@ApiModel(value = "SmsGroupActivity", description = "拼团活动")
@TableName("sms_group_activity")
public class SmsGroupActivity implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "活动名称")
    private String name;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "商品SKU ID")
    private Long productSkuId;

    @ApiModelProperty(value = "拼团价格")
    private BigDecimal groupPrice;

    @ApiModelProperty(value = "原价")
    private BigDecimal originalPrice;

    @ApiModelProperty(value = "拼团总库存")
    private Integer groupStock;

    @ApiModelProperty(value = "成团人数")
    private Integer groupCount;

    @ApiModelProperty(value = "拼团有效期(小时)")
    private Integer groupDuration;

    @ApiModelProperty(value = "已成功成团数")
    private Integer successCount;

    @ApiModelProperty(value = "已参与人数")
    private Integer personCount;

    @ApiModelProperty(value = "状态: 0-未开始, 1-进行中, 2-已结束, 3-已关闭")
    private Integer status;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
