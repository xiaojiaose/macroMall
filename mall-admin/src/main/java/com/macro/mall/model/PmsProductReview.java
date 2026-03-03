package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 商品评价实体
 */
@Data
@ApiModel(value = "PmsProductReview", description = "商品评价")
@TableName("pms_product_review")
public class PmsProductReview implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "商品SKU ID")
    private Long productSkuId;

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "订单商品ID")
    private Long orderItemId;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "会员昵称")
    private String memberNickname;

    @ApiModelProperty(value = "评分: 1-5星")
    private Integer starScore;

    @ApiModelProperty(value = "评价内容")
    private String reviewContent;

    @ApiModelProperty(value = "评价图片,多个逗号分隔")
    private String reviewPics;

    @ApiModelProperty(value = "是否显示: 0-隐藏, 1-显示")
    private Integer isShow;

    @ApiModelProperty(value = "回复状态: 0-未回复, 1-已回复")
    private Integer replyStatus;

    @ApiModelProperty(value = "商家回复内容")
    private String replyContent;

    @ApiModelProperty(value = "商家回复时间")
    private Date replyTime;

    @ApiModelProperty(value = "回复店铺ID")
    private Long shopIdReply;

    @ApiModelProperty(value = "回复人ID")
    private Long replyMemberId;

    @ApiModelProperty(value = "删除状态: 0-未删除, 1-已删除")
    private Integer deleteStatus;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
