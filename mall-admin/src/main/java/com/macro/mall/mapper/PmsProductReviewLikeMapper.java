package com.macro.mall.mapper;

import com.macro.mall.model.PmsProductReviewLike;
import com.macro.mall.model.PmsProductReviewLikeExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PmsProductReviewLikeMapper {
    long countByExample(PmsProductReviewLikeExample example);

    int deleteByExample(PmsProductReviewLikeExample example);

    int deleteByPrimaryKey(Long id);

    int insert(PmsProductReviewLike record);

    int insertSelective(PmsProductReviewLike record);

    List<PmsProductReviewLike> selectByExample(PmsProductReviewLikeExample example);

    PmsProductReviewLike selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") PmsProductReviewLike record, @Param("example") PmsProductReviewLikeExample example);

    int updateByExample(@Param("record") PmsProductReviewLike record, @Param("example") PmsProductReviewLikeExample example);

    int updateByPrimaryKeySelective(PmsProductReviewLike record);

    int updateByPrimaryKey(PmsProductReviewLike record);
}
