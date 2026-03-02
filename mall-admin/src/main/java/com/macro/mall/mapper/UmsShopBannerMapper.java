package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopBanner;
import com.macro.mall.model.UmsShopBannerExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopBannerMapper {
    long countByExample(UmsShopBannerExample example);

    int deleteByExample(UmsShopBannerExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopBanner record);

    int insertSelective(UmsShopBanner record);

    List<UmsShopBanner> selectByExample(UmsShopBannerExample example);

    UmsShopBanner selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopBanner record, @Param("example") UmsShopBannerExample example);

    int updateByExample(@Param("record") UmsShopBanner record, @Param("example") UmsShopBannerExample example);

    int updateByPrimaryKeySelective(UmsShopBanner record);

    int updateByPrimaryKey(UmsShopBanner record);
}
