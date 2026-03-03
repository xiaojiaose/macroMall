package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 商户通知实体
 */
@Data
@ApiModel(value = "UmsShopMessage", description = "商户通知")
@TableName("ums_shop_message")
public class UmsShopMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "消息类型: order-新订单, refund-售后, settlement-结算, system-系统")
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
