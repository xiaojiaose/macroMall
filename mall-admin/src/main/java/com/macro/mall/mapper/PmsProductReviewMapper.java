package com.macro.mall.mapper;

import com.macro.mall.model.PmsProductReview;
import com.macro.mall.model.PmsProductReviewExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PmsProductReviewMapper {
    long countByExample(PmsProductReviewExample example);

    int deleteByExample(PmsProductReviewExample example);

    int deleteByPrimaryKey(Long id);

    int insert(PmsProductReview record);

    int insertSelective(PmsProductReview record);

    List<PmsProductReview> selectByExample(PmsProductReviewExample example);

    PmsProductReview selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") PmsProductReview record, @Param("example") PmsProductReviewExample example);

    int updateByExample(@Param("record") PmsProductReview record, @Param("example") PmsProductReviewExample example);

    int updateByPrimaryKeySelective(PmsProductReview record);

    int updateByPrimaryKey(PmsProductReview record);
}
