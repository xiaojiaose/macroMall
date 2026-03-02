package com.macro.mall.mapper;

import com.macro.mall.model.SmsFullReduce;
import com.macro.mall.model.SmsFullReduceExample;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface SmsFullReduceMapper {
    long countByExample(SmsFullReduceExample example);

    int deleteByExample(SmsFullReduceExample example);

    int deleteByPrimaryKey(Long id);

    int insert(SmsFullReduce record);

    int insertSelective(SmsFullReduce record);

    List<SmsFullReduce> selectByExample(SmsFullReduceExample example);

    SmsFullReduce selectByPrimaryKey(Long id);

    int updateByExampleSelective(@Param("record") SmsFullReduce record, @Param("example") SmsFullReduceExample example);

    int updateByExample(@Param("record") SmsFullReduce record, @Param("example") SmsFullReduceExample example);

    int updateByPrimaryKeySelective(SmsFullReduce record);

    int updateByPrimaryKey(SmsFullReduce record);
}
