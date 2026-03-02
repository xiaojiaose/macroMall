package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息记录实体
 */
@Data
@ApiModel(value = "UmsMessage", description = "消息记录")
public class UmsMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "接收会员ID(系统消息)")
    private Long memberId;

    @ApiModelProperty(value = "接收店铺ID(商户消息)")
    private Long shopId;

    @ApiModelProperty(value = "消息模板ID")
    private Long templateId;

    @ApiModelProperty(value = "消息类型")
    private String messageType;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "内容")
    private String content;

    @ApiModelProperty(value = "发送方式: 1-系统消息, 2-短信, 3-邮件, 4-微信")
    private Integer sendType;

    @ApiModelProperty(value = "发送状态: 0-待发送, 1-已发送, 2-发送失败")
    private Integer sendStatus;

    @ApiModelProperty(value = "发送时间")
    private Date sendTime;

    @ApiModelProperty(value = "阅读状态: 0-未读, 1-已读")
    private Integer readStatus;

    @ApiModelProperty(value = "阅读时间")
    private Date readTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
