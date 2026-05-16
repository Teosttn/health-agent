package com.health.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("vital_signs_sleep")
public class VitalSignsSleep {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private LocalDate recordDate;
    private BigDecimal sleepHours;
    private Integer sleepQuality;
    private Integer wakeCount;
    private String notes;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
