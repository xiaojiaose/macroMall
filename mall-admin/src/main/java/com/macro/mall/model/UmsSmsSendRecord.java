package com.macro.mall.model;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 短信发送记录实体
 */
@Data
@ApiModel(value = "UmsSmsSendRecord", description = "短信发送记录")
public class UmsSmsSendRecord implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "主键ID")
    private Long id;

    @ApiModelProperty(value = "手机号")
    private String phone;

    @ApiModelProperty(value = "模板编码")
    private String templateCode;

    @ApiModelProperty(value = "模板参数(JSON)")
    private String templateParams;

    @ApiModelProperty(value = "短信内容")
    private String content;

    @ApiModelProperty(value = "发送状态: 0-待发送, 1-成功, 2-失败")
    private Integer sendStatus;

    @ApiModelProperty(value = "发送时间")
    private Date sendTime;

    @ApiModelProperty(value = "错误码")
    private String errorCode;

    @ApiModelProperty(value = "错误信息")
    private String errorMsg;

    @ApiModelProperty(value = "创建时间")
    private Date createTime;
}
