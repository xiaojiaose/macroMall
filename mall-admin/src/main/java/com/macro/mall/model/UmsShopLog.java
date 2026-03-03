package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 店铺操作日志实体
 */
@Data
@ApiModel(value = "UmsShopLog", description = "店铺操作日志")
@TableName("ums_shop_log")
public class UmsShopLog implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "操作类型: apply-申请, approve-审核通过, reject-审核拒绝, freeze-冻结, unfreeze-解冻, close-关闭, reopen-重开, upgrade-升级, withdraw-提现")
    private String operateType;

    @ApiModelProperty(value = "操作状态: 0-待处理, 1-成功, 2-失败")
    private Integer operateStatus;

    @ApiModelProperty(value = "涉及金额(如有)")
    private BigDecimal operateAmount;

    @ApiModelProperty(value = "操作详情")
    private String operateDetail;

    @ApiModelProperty(value = "操作人ID")
    private Long operatorId;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorName;

    @ApiModelProperty(value = "操作人类型: 1-平台, 2-商户, 3-系统")
    private Integer operatorType;

    @ApiModelProperty(value = "IP地址")
    private String ipAddress;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
