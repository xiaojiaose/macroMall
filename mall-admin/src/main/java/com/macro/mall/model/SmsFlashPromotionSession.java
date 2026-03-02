package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 限时抢购场次实体
 */
@Data
@ApiModel(value = "SmsFlashPromotionSession", description = "限时抢购场次")
public class SmsFlashPromotionSession implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "店铺ID(平台活动为NULL)")
    private Long shopId;

    @ApiModelProperty(value = "场次名称,如: 10:00场")
    private String name;

    @ApiModelProperty(value = "开始时间")
    private Date startTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "状态: 0-禁用, 1-启用")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
