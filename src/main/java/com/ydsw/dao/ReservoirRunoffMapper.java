package com.ydsw.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ydsw.domain.ReservoirRunoff;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 水库月度径流数据表 Mapper
 * @TableName tb_reservoir_runoff
 */
@Mapper
public interface ReservoirRunoffMapper extends BaseMapper<ReservoirRunoff> {

    /**
     * 按年份查询三个水库的月度径流（按站名排序，保证前端图例顺序稳定）
     */
    @Select("SELECT * FROM tb_reservoir_runoff " +
            "WHERE year = #{year} AND station IN ('三门峡','小浪底','花园口') " +
            "ORDER BY CASE station WHEN '三门峡' THEN 1 WHEN '小浪底' THEN 2 WHEN '花园口' THEN 3 ELSE 9 END")
    List<ReservoirRunoff> selectByYear(@Param("year") Integer year);

    /**
     * 查询库中可用的年份（供接口/前端参考）
     */
    @Select("SELECT DISTINCT year FROM tb_reservoir_runoff ORDER BY year DESC")
    List<Integer> selectYears();
}
