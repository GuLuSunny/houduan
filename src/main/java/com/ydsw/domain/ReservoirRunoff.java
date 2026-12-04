package com.ydsw.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 水库月度径流量（单位：亿m³）
 * @TableName tb_reservoir_runoff
 */
@TableName(value = "tb_reservoir_runoff")
@Data
public class ReservoirRunoff implements Serializable {

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField(value = "year")
    private Integer year;

    @TableField(value = "station")
    private String station;

    @TableField(value = "m1")
    private BigDecimal m1;
    @TableField(value = "m2")
    private BigDecimal m2;
    @TableField(value = "m3")
    private BigDecimal m3;
    @TableField(value = "m4")
    private BigDecimal m4;
    @TableField(value = "m5")
    private BigDecimal m5;
    @TableField(value = "m6")
    private BigDecimal m6;
    @TableField(value = "m7")
    private BigDecimal m7;
    @TableField(value = "m8")
    private BigDecimal m8;
    @TableField(value = "m9")
    private BigDecimal m9;
    @TableField(value = "m10")
    private BigDecimal m10;
    @TableField(value = "m11")
    private BigDecimal m11;
    @TableField(value = "m12")
    private BigDecimal m12;

    @TableField(value = "annual_flow")
    private BigDecimal annualFlow;

    @TableField(value = "flood_flow")
    private BigDecimal floodFlow;

    @TableField(value = "flood_ratio")
    private BigDecimal floodRatio;

    @TableField(value = "create_time")
    private Date createTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
