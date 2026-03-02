package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopLog;
import com.macro.mall.model.UmsShopLogExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopLogMapper {
    long countByExample(UmsShopLogExample example);

    int deleteByExample(UmsShopLogExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopLog record);

    int insertSelective(UmsShopLog record);

    List<UmsShopLog> selectByExample(UmsShopLogExample example);

    UmsShopLog selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopLog record, @Param("example") UmsShopLogExample example);

    int updateByExample(@Param("record") UmsShopLog record, @Param("example") UmsShopLogExample example);

    int updateByPrimaryKeySelective(UmsShopLog record);

    int updateByPrimaryKey(UmsShopLog record);
}
