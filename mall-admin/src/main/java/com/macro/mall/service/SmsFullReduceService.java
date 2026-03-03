package com.macro.mall.service;

import com.macro.mall.model.SmsFullReduce;

import java.util.List;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 满减满折活动Service
 */
public interface SmsFullReduceService extends IService<SmsFullReduce> {

    /**
     * 创建活动
     */
    int create(SmsFullReduce fullReduce);

    /**
     * 更新活动
     */
    int update(SmsFullReduce fullReduce);

    /**
     * 删除活动
     */
    int delete(Long id);

    /**
     * 获取活动详情
     */
    SmsFullReduce getDetail(Long id);

    /**
     * 分页查询活动
     */
    List<SmsFullReduce> list(Long shopId, Integer status, Integer pageNum, Integer pageSize);

    /**
     * 更新活动状态
     */
    int updateStatus(Long id, Integer status);
}
