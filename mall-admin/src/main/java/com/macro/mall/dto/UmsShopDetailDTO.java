package com.macro.mall.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 店铺基本信息DTO
 */
@Data
@ApiModel(value = "UmsShopDetailDTO", description = "店铺详细信息")
public class UmsShopDetailDTO {

    @ApiModelProperty(value = "店铺ID")
    private Long id;

    @ApiModelProperty(value = "店铺名称")
    private String shopName;

    @ApiModelProperty(value = "店铺编码")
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

    @ApiModelProperty(value = "店铺状态: 0-关闭, 1-营业, 2-冻结, 3-待审核")
    private Integer shopStatus;

    @ApiModelProperty(value = "店铺等级: 1-普通, 2-优质, 3-金牌, 4-钻石")
    private Integer shopLevel;

    @ApiModelProperty(value = "商品数量")
    private Integer productCount;

    @ApiModelProperty(value = "订单数量")
    private Integer orderCount;

    @ApiModelProperty(value = "好评率")
    private BigDecimal goodRating;

    @ApiModelProperty(value = "开店时间")
    private Date openTime;
}
