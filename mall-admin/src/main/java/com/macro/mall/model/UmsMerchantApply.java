package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.util.Date;

/**
 * 商户入驻申请实体
 */
@Data
@ApiModel(value = "UmsMerchantApply", description = "商户入驻申请")
@TableName("ums_merchant_apply")
public class UmsMerchantApply implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "申请编号")
    private String applyNo;

    @ApiModelProperty(value = "申请店铺名称")
    private String shopName;

    @ApiModelProperty(value = "申请店铺编码")
    private String shopCode;

    @ApiModelProperty(value = "店铺类型: 1-旗舰店, 2-专卖店, 3-专营店, 4-普通店")
    private Integer shopType;

    @ApiModelProperty(value = "申请类型: 1-新入驻, 2-续期, 3-升级")
    private Integer applyType;

    @ApiModelProperty(value = "申请人姓名")
    private String applierName;

    @ApiModelProperty(value = "申请人电话")
    private String applierPhone;

    @ApiModelProperty(value = "申请人邮箱")
    private String applierEmail;

    @ApiModelProperty(value = "申请人身份证号")
    private String applierIdCard;

    @ApiModelProperty(value = "公司名称(企业入驻)")
    private String companyName;

    @ApiModelProperty(value = "公司电话")
    private String companyPhone;

    @ApiModelProperty(value = "营业执照号")
    private String businessLicenseNo;

    @ApiModelProperty(value = "营业执照图片URL")
    private String businessLicense;

    @ApiModelProperty(value = "身份证正面")
    private String idCardFront;

    @ApiModelProperty(value = "身份证背面")
    private String idCardBack;

    @ApiModelProperty(value = "所在省份")
    private String province;

    @ApiModelProperty(value = "所在城市")
    private String city;

    @ApiModelProperty(value = "所在区/县")
    private String district;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "开户银行")
    private String bankName;

    @ApiModelProperty(value = "银行账号")
    private String bankAccount;

    @ApiModelProperty(value = "持卡人姓名")
    private String bankHolder;

    @ApiModelProperty(value = "申请状态: 0-待审核, 1-审核通过, 2-审核拒绝, 3-已撤回")
    private Integer applyStatus;

    @ApiModelProperty(value = "拒绝原因")
    private String rejectReason;

    @ApiModelProperty(value = "申请备注")
    private String applyRemark;

    @ApiModelProperty(value = "审核人ID")
    private Long auditorId;

    @ApiModelProperty(value = "审核人姓名")
    private String auditorName;

    @ApiModelProperty(value = "审核时间")
    private Date auditTime;

    @ApiModelProperty(value = "审核备注")
    private String auditRemark;

    @ApiModelProperty(value = "关联店铺ID(审核通过后)")
    private Long shopId;

    @ApiModelProperty(value = "关联管理员ID(审核通过后创建)")
    private Long adminUserId;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
