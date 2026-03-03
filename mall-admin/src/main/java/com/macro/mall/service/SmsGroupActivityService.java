package com.macro.mall.service;

import com.macro.mall.model.SmsGroupActivity;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 拼团活动Service
 */
public interface SmsGroupActivityService extends IService<SmsGroupActivity> {

    /**
     * 创建拼团活动
     */
    int create(SmsGroupActivity activity);

    /**
     * 更新拼团活动
     */
    int update(SmsGroupActivity activity);

    /**
     * 删除拼团活动
     */
    int delete(Long id);

    /**
     * 获取活动详情
     */
    SmsGroupActivity getDetail(Long id);

    /**
     * 分页查询活动
     */
    List<SmsGroupActivity> list(Long shopId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 更新活动状态
     */
    int updateStatus(Long id, Integer status);
}
