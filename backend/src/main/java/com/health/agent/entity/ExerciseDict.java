package com.health.agent.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("exercise_dict")
public class ExerciseDict {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String icon;
    private BigDecimal met;
    private Integer sortOrder;
    private Integer enabled;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
