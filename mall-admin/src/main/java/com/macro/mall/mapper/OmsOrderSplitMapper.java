package com.macro.mall.mapper;

import com.macro.mall.model.OmsOrderSplit;
import com.macro.mall.model.OmsOrderSplitExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OmsOrderSplitMapper {
    long countByExample(OmsOrderSplitExample example);

    int deleteByExample(OmsOrderSplitExample example);

    int deleteByPrimaryKey(Long id);

    int insert(OmsOrderSplit record);

    int insertSelective(OmsOrderSplit record);

    List<OmsOrderSplit> selectByExample(OmsOrderSplitExample example);

    OmsOrderSplit selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") OmsOrderSplit record, @Param("example") OmsOrderSplitExample example);

    int updateByExample(@Param("record") OmsOrderSplit record, @Param("example") OmsOrderSplitExample example);

    int updateByPrimaryKeySelective(OmsOrderSplit record);

    int updateByPrimaryKey(OmsOrderSplit record);
}
