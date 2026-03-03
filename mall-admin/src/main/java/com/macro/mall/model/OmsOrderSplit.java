package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 子订单实体
 * 订单拆分后,每个店铺生成一个子订单
 */
@Data
@ApiModel(value = "OmsOrderSplit", description = "子订单")
@TableName("oms_order_split")
public class OmsOrderSplit implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "子订单编号")
    private String splitNo;

    @ApiModelProperty(value = "父订单ID")
    private Long orderId;

    @ApiModelProperty(value = "父订单编号")
    private String orderNo;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "实付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "运费金额")
    private BigDecimal freightAmount;

    @ApiModelProperty(value = "优惠金额")
    private BigDecimal discountAmount;

    @ApiModelProperty(value = "优惠券金额")
    private BigDecimal couponAmount;

    @ApiModelProperty(value = "发票信息")
    private String billContent;

    @ApiModelProperty(value = "订单备注")
    private String note;

    @ApiModelProperty(value = "确认收货状态: 0->未确认, 1->已确认")
    private Integer confirmStatus;

    @ApiModelProperty(value = "删除状态: 0->未删除, 1->已删除")
    private Integer deleteStatus;

    @ApiModelProperty(value = "支付时间")
    private Date paymentTime;

    @ApiModelProperty(value = "发货时间")
    private Date deliveryTime;

    @ApiModelProperty(value = "收货时间")
    private Date receiveTime;

    @ApiModelProperty(value = "拆单状态: 1-待拆单, 2-已拆单, 3-拆单失败")
    private Integer splitStatus;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
