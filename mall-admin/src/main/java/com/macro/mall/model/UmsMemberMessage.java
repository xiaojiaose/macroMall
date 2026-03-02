package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 会员站内信实体
 */
@Data
@ApiModel(value = "UmsMemberMessage", description = "会员站内信")
public class UmsMemberMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "消息类型: order-订单, refund-售后, coupon-优惠, system-系统")
    private String messageType;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "内容")
    private String content;

    @ApiModelProperty(value = "消息链接")
    private String messageLink;

    @ApiModelProperty(value = "关联ID")
    private Long linkId;

    @ApiModelProperty(value = "是否已读: 0-否, 1-是")
    private Integer isRead;

    @ApiModelProperty(value = "阅读时间")
    private Date readTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
