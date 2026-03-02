package com.macro.mall.config;

import com.macro.mall.component.ShopDataScopeInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * MyBatis相关配置
 * Created by macro on 2019/4/8.
 */
@Configuration
@EnableTransactionManagement
@MapperScan({"com.macro.mall.mapper","com.macro.mall.dao"})
public class MyBatisConfig {

    /**
     * 配置数据隔离拦截器
     * 商户用户查询时自动添加shop_id过滤
     */
    @Bean
    public ShopDataScopeInterceptor shopDataScopeInterceptor() {
        return new ShopDataScopeInterceptor();
    }
}
