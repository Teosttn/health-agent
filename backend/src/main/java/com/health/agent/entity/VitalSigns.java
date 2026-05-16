package com.health.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("vital_signs")
public class VitalSigns {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private LocalDate recordDate;
    private String category; // basic/sleep/diet/exercise
    private Integer heartRate;
    private Integer systolicPressure;
    private Integer diastolicPressure;
    private BigDecimal bloodSugar;
    private BigDecimal weight;
    private BigDecimal sleepHours;
    private BigDecimal temperature;
    private String notes;
    // 睡眠
    private Integer sleepQuality;
    private Integer wakeCount;
    // 饮食
    private Integer calories;
    private BigDecimal waterIntake;
    private Integer mealCount;
    // 运动
    private String exerciseType;
    private Integer exerciseDuration;
    private String exerciseIntensity;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
