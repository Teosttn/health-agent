package com.health.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("vital_signs_basic")
public class VitalSignsBasic {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private LocalDate recordDate;
    private Integer heartRate;
    private Integer systolicPressure;
    private Integer diastolicPressure;
    private BigDecimal bloodSugar;
    private BigDecimal weight;
    private BigDecimal temperature;
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
