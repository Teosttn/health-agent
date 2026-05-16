package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.VitalSignsBasic;
import com.health.agent.mapper.VitalSignsBasicMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class VitalSignsBasicService extends ServiceImpl<VitalSignsBasicMapper, VitalSignsBasic> {

    public List<VitalSignsBasic> getByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return lambdaQuery()
            .eq(VitalSignsBasic::getUserId, userId)
            .between(VitalSignsBasic::getRecordDate, startDate, endDate)
            .orderByDesc(VitalSignsBasic::getRecordDate)
            .list();
    }
}
