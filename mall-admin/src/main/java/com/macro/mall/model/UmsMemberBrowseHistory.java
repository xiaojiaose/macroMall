package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 浏览历史实体
 */
@Data
@ApiModel(value = "UmsMemberBrowseHistory", description = "浏览历史")
public class UmsMemberBrowseHistory implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "会员ID")
    private Long memberId;

    @ApiModelProperty(value = "商品ID")
    private Long productId;

    @ApiModelProperty(value = "店铺ID")
    private Long shopId;

    @ApiModelProperty(value = "浏览时间")
    private Date browseTime;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
