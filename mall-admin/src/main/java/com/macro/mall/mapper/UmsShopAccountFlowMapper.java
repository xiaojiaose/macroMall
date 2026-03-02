package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopAccountFlow;
import com.macro.mall.model.UmsShopAccountFlowExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopAccountFlowMapper {
    long countByExample(UmsShopAccountFlowExample example);

    int deleteByExample(UmsShopAccountFlowExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopAccountFlow record);

    int insertSelective(UmsShopAccountFlow record);

    List<UmsShopAccountFlow> selectByExample(UmsShopAccountFlowExample example);

    UmsShopAccountFlow selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopAccountFlow record, @Param("example") UmsShopAccountFlowExample example);

    int updateByExample(@Param("record") UmsShopAccountFlow record, @Param("example") UmsShopAccountFlowExample example);

    int updateByPrimaryKeySelective(UmsShopAccountFlow record);

    int updateByPrimaryKey(UmsShopAccountFlow record);
}
