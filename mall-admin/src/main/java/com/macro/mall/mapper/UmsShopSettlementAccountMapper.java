package com.macro.mall.mapper;

import com.macro.mall.model.UmsShopSettlementAccount;
import com.macro.mall.model.UmsShopSettlementAccountExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface UmsShopSettlementAccountMapper {
    long countByExample(UmsShopSettlementAccountExample example);

    int deleteByExample(UmsShopSettlementAccountExample example);

    int deleteByPrimaryKey(Long id);

    int insert(UmsShopSettlementAccount record);

    int insertSelective(UmsShopSettlementAccount record);

    List<UmsShopSettlementAccount> selectByExample(UmsShopSettlementAccountExample example);

    UmsShopSettlementAccount selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") UmsShopSettlementAccount record, @Param("example") UmsShopSettlementAccountExample example);

    int updateByExample(@Param("record") UmsShopSettlementAccount record, @Param("example") UmsShopSettlementAccountExample example);

    int updateByPrimaryKeySelective(UmsShopSettlementAccount record);

    int updateByPrimaryKey(UmsShopSettlementAccount record);
}
