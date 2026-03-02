package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消息模板实体
 */
@Data
@ApiModel(value = "UmsMessageTemplate", description = "消息模板")
public class UmsMessageTemplate implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "模板编码")
    private String code;

    @ApiModelProperty(value = "模板名称")
    private String name;

    @ApiModelProperty(value = "标题模板")
    private String title;

    @ApiModelProperty(value = "内容模板")
    private String content;

    @ApiModelProperty(value = "类型: 1-系统消息, 2-短信, 3-邮件, 4-微信模板消息")
    private Integer type;

    @ApiModelProperty(value = "状态: 0-禁用, 1-启用")
    private Integer status;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
}
