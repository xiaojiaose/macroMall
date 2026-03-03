package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 店铺实体
 */
@Data
@ApiModel(value = "UmsShop", description = "店铺")
@TableName("ums_shop")
public class UmsShop implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "店铺编码(唯一)")
    private String shopCode;

    @ApiModelProperty(value = "店铺类型: 1-旗舰店, 2-专卖店, 3-专营店, 4-普通店")
    private Integer shopType;

    @ApiModelProperty(value = "店铺Logo")
    private String logo;

    @ApiModelProperty(value = "店铺横幅")
    private String banner;

    @ApiModelProperty(value = "店铺简介")
    private String description;

    @ApiModelProperty(value = "联系人姓名")
    private String contactName;

    @ApiModelProperty(value = "联系电话")
    private String contactPhone;

    @ApiModelProperty(value = "联系邮箱")
    private String contactEmail;

    @ApiModelProperty(value = "所在省份")
    private String province;

    @ApiModelProperty(value = "所在城市")
    private String city;

    @ApiModelProperty(value = "所在区/县")
    private String district;

    @ApiModelProperty(value = "详细地址")
    private String address;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude;

    @ApiModelProperty(value = "营业执照图片URL")
    private String businessLicense;

    @ApiModelProperty(value = "身份证正面")
    private String idCardFront;

    @ApiModelProperty(value = "身份证背面")
    private String idCardBack;

    @ApiModelProperty(value = "店铺状态: 0-关闭, 1-营业, 2-冻结, 3-待审核, 4-清退中, 5-已清退")
    private Integer shopStatus;

    @ApiModelProperty(value = "账号状态: 0-禁用, 1-启用")
    private Integer accountStatus;

    @ApiModelProperty(value = "冻结金额(保证金)")
    private BigDecimal frozenAmount;

    @ApiModelProperty(value = "抽成比例(%)")
    private BigDecimal commissionRate;

    @ApiModelProperty(value = "结算周期(天)")
    private Integer settlementCycle;

    @ApiModelProperty(value = "店铺等级: 1-普通, 2-优质, 3-金牌, 4-钻石")
    private Integer shopLevel;

    @ApiModelProperty(value = "开店时间")
    private Date openTime;

    @ApiModelProperty(value = "关店时间")
    private Date closeTime;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;

    @ApiModelProperty(value = "备注")
    private String note;
}
