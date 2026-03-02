package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopMessage;
import com.macro.mall.model.UmsShopMessageExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopMessageMapper {
    long countByExample(UmsShopMessageExample example);

    int deleteByExample(UmsShopMessageExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopMessage record);

    int insertSelective(UmsShopMessage record);

    List<UmsShopMessage> selectByExample(UmsShopMessageExample example);

    UmsShopMessage selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopMessage record, @Param("example") UmsShopMessageExample example);

    int updateByExample(@Param("record") UmsShopMessage record, @Param("example") UmsShopMessageExample example);

    int updateByPrimaryKeySelective(UmsShopMessage record);

    int updateByPrimaryKey(UmsShopMessage record);
}
