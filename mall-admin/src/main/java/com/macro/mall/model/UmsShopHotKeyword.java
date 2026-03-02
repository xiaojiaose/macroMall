package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 热门搜索实体
 */
@Data
@ApiModel(value = "UmsShopHotKeyword", description = "热门搜索")
public class UmsShopHotKeyword implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "店铺ID(NULL为平台)")
    private Long shopId;

    @ApiModelProperty(value = "关键词")
    private String keyword;

    @ApiModelProperty(value = "类型: 0-平台, 1-店铺")
    private Integer keywordType;

    @ApiModelProperty(value = "点击次数")
    private Integer clickCount;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "状态: 0-禁用, 1-启用")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
