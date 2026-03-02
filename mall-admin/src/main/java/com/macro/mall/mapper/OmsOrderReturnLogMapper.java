package com.macro.mall.mapper;

import com.macro.mall.model.OmsOrderReturnLog;
import com.macro.mall.model.OmsOrderReturnLogExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface OmsOrderReturnLogMapper {
    long countByExample(OmsOrderReturnLogExample example);

    int deleteByExample(OmsOrderReturnLogExample example);

    int deleteByPrimaryKey(Long id);

    int insert(OmsOrderReturnLog record);

    int insertSelective(OmsOrderReturnLog record);

    List<OmsOrderReturnLog> selectByExample(OmsOrderReturnLogExample example);

    OmsOrderReturnLog selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") OmsOrderReturnLog record, @Param("example") OmsOrderReturnLogExample example);

    int updateByExample(@Param("record") OmsOrderReturnLog record, @Param("example") OmsOrderReturnLogExample example);

    int updateByPrimaryKeySelective(OmsOrderReturnLog record);

    int updateByPrimaryKey(OmsOrderReturnLog record);
}
