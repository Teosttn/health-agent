package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.VitalSignsSleep;
import com.health.agent.mapper.VitalSignsSleepMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class VitalSignsSleepService extends ServiceImpl<VitalSignsSleepMapper, VitalSignsSleep> {

    public List<VitalSignsSleep> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
            .eq(VitalSignsSleep::getUserId, userId)
            .between(VitalSignsSleep::getRecordDate, startDate, endDate)
            .orderByDesc(VitalSignsSleep::getRecordDate)
            .list();
    }
}
