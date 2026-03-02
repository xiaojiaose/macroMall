package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopReview;
import com.macro.mall.model.UmsShopReviewExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopReviewMapper {
    long countByExample(UmsShopReviewExample example);

    int deleteByExample(UmsShopReviewExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopReview record);

    int insertSelective(UmsShopReview record);

    List<UmsShopReview> selectByExample(UmsShopReviewExample example);

    UmsShopReview selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopReview record, @Param("example") UmsShopReviewExample example);

    int updateByExample(@Param("record") UmsShopReview record, @Param("example") UmsShopReviewExample example);

    int updateByPrimaryKeySelective(UmsShopReview record);

    int updateByPrimaryKey(UmsShopReview record);
}
