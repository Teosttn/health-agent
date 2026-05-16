package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.VitalSignsDiet;
import com.health.agent.mapper.VitalSignsDietMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class VitalSignsDietService extends ServiceImpl<VitalSignsDietMapper, VitalSignsDiet> {

    public List<VitalSignsDiet> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
            .eq(VitalSignsDiet::getUserId, userId)
            .between(VitalSignsDiet::getRecordDate, startDate, endDate)
            .orderByDesc(VitalSignsDiet::getRecordDate)
            .list();
    }
}
