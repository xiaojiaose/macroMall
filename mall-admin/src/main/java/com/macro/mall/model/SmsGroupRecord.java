package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 拼团记录实体
 */
@Data
@ApiModel(value = "SmsGroupRecord", description = "拼团记录")
public class SmsGroupRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "活动ID")
    private Long activityId;

    @ApiModelProperty(value = "团编号")
    private String groupNo;

    @ApiModelProperty(value = "团长ID")
    private Long leaderId;

    @ApiModelProperty(value = "团长昵称")
    private String leaderName;

    @ApiModelProperty(value = "参团会员ID")
    private Long memberId;

    @ApiModelProperty(value = "会员昵称")
    private String memberName;

    @ApiModelProperty(value = "会员头像")
    private String memberAvatar;

    @ApiModelProperty(value = "状态: 0-拼团中, 1-拼团成功, 2-拼团失败")
    private Integer status;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "过期时间")
    private Date expireTime;

    @ApiModelProperty(value = "成功时间")
    private Date successTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
