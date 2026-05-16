package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.VitalSigns;
import com.health.agent.mapper.VitalSignsMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class VitalSignsService extends ServiceImpl<VitalSignsMapper, VitalSigns> {

    public List<VitalSigns> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
            .eq(VitalSigns::getUserId, userId)
            .between(VitalSigns::getRecordDate, startDate, endDate)
            .orderByDesc(VitalSigns::getRecordDate)
            .list();
    }
}
