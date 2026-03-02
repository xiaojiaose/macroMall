package com.macro.mall.mapper;

import com.macro.mall.model.UmsMerchantApply;
import com.macro.mall.model.UmsMerchantApplyExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsMerchantApplyMapper {
    long countByExample(UmsMerchantApplyExample example);

    int deleteByExample(UmsMerchantApplyExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsMerchantApply record);

    int insertSelective(UmsMerchantApply record);

    List<UmsMerchantApply> selectByExample(UmsMerchantApplyExample example);

    UmsMerchantApply selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsMerchantApply record, @Param("example") UmsMerchantApplyExample example);

    int updateByExample(@Param("record") UmsMerchantApply record, @Param("example") UmsMerchantApplyExample example);

    int updateByPrimaryKeySelective(UmsMerchantApply record);

    int updateByPrimaryKey(UmsMerchantApply record);
}
