package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 退货日志实体
 */
@Data
@ApiModel(value = "OmsOrderReturnLog", description = "退货日志")
@TableName("oms_order_return_log")
public class OmsOrderReturnLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "退货申请ID")
    private Long returnApplyId;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "操作类型: submit-提交, receive-确认收货, reject-拒绝, refund-退款, complete-完成")
    private String operateType;

    @ApiModelProperty(value = "操作状态: 0-待处理, 1-成功, 2-失败")
    private Integer operateStatus;

    @ApiModelProperty(value = "涉及金额")
    private BigDecimal operateAmount;

    @ApiModelProperty(value = "操作详情")
    private String operateDetail;

    @ApiModelProperty(value = "操作人ID")
    private Long operatorId;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorName;

    @ApiModelProperty(value = "操作人类型: 1-平台, 2-商户, 3-会员")
    private Integer operatorType;

    @ApiModelProperty(value = "IP地址")
    private String ipAddress;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
