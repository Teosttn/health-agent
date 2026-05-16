package com.health.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("vital_signs_exercise")
public class VitalSignsExercise {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private LocalDate recordDate;
    private Long exerciseDictId;
    private String exerciseName;
    private Integer duration;
    private String intensity;
    private Integer caloriesBurned;
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
