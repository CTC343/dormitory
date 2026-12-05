package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName(value = "utility_config")
public class UtilityConfig {
    @TableId(value = "id")
    private Integer id;

    @TableField("electric_limit")
    private BigDecimal electricLimit;

    @TableField("water_limit")
    private BigDecimal waterLimit;

    @TableField("update_time")
    private String updateTime;
}
