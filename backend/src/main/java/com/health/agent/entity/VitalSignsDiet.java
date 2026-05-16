package com.health.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("vital_signs_diet")
public class VitalSignsDiet {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private LocalDate recordDate;
    private Integer calories;
    private BigDecimal waterIntake;
    private Integer mealCount;
    private BigDecimal protein;
    private BigDecimal carbs;
    private BigDecimal fat;
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
