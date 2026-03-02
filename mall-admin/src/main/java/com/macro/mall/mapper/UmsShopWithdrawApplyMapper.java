package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopWithdrawApply;
import com.macro.mall.model.UmsShopWithdrawApplyExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopWithdrawApplyMapper {
    long countByExample(UmsShopWithdrawApplyExample example);

    int deleteByExample(UmsShopWithdrawApplyExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopWithdrawApply record);

    int insertSelective(UmsShopWithdrawApply record);

    List<UmsShopWithdrawApply> selectByExample(UmsShopWithdrawApplyExample example);

    UmsShopWithdrawApply selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopWithdrawApply record, @Param("example") UmsShopWithdrawApplyExample example);

    int updateByExample(@Param("record") UmsShopWithdrawApply record, @Param("example") UmsShopWithdrawApplyExample example);

    int updateByPrimaryKeySelective(UmsShopWithdrawApply record);

    int updateByPrimaryKey(UmsShopWithdrawApply record);
}
