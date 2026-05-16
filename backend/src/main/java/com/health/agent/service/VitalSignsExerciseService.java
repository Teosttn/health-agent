package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.VitalSignsExercise;
import com.health.agent.mapper.VitalSignsExerciseMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class VitalSignsExerciseService extends ServiceImpl<VitalSignsExerciseMapper, VitalSignsExercise> {

    public List<VitalSignsExercise> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
            .eq(VitalSignsExercise::getUserId, userId)
            .between(VitalSignsExercise::getRecordDate, startDate, endDate)
            .orderByDesc(VitalSignsExercise::getRecordDate)
            .list();
    }
}
