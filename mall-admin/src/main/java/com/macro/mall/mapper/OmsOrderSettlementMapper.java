package com.macro.mall.mapper;

import com.macro.mall.model.OmsOrderSettlement;
import com.macro.mall.model.OmsOrderSettlementExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OmsOrderSettlementMapper {
    long countByExample(OmsOrderSettlementExample example);

    int deleteByExample(OmsOrderSettlementExample example);

    int deleteByPrimaryKey(Long id);

    int insert(OmsOrderSettlement record);

    int insertSelective(OmsOrderSettlement record);

    List<OmsOrderSettlement> selectByExample(OmsOrderSettlementExample example);

    OmsOrderSettlement selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") OmsOrderSettlement record, @Param("example") OmsOrderSettlementExample example);

    int updateByExample(@Param("record") OmsOrderSettlement record, @Param("example") OmsOrderSettlementExample example);

    int updateByPrimaryKeySelective(OmsOrderSettlement record);

    int updateByPrimaryKey(OmsOrderSettlement record);
}
