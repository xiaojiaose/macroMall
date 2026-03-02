package com.macro.mall.mapper;

import com.macro.mall.model.PmsProductFavorite;
import com.macro.mall.model.PmsProductFavoriteExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface PmsProductFavoriteMapper {
    long countByExample(PmsProductFavoriteExample example);

    int deleteByExample(PmsProductFavoriteExample example);

    int deleteByPrimaryKey(Long id);

    int insert(PmsProductFavorite record);

    int insertSelective(PmsProductFavorite record);

    List<PmsProductFavorite> selectByExample(PmsProductFavoriteExample example);

    PmsProductFavorite selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") PmsProductFavorite record, @Param("example") PmsProductFavoriteExample example);

    int updateByExample(@Param("record") PmsProductFavorite record, @Param("example") PmsProductFavoriteExample example);

    int updateByPrimaryKeySelective(PmsProductFavorite record);

    int updateByPrimaryKey(PmsProductFavorite record);
}
