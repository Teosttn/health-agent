package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.HealthProfile;
import com.health.agent.mapper.HealthProfileMapper;
import org.springframework.stereotype.Service;

@Service
public class HealthProfileService extends ServiceImpl<HealthProfileMapper, HealthProfile> {

    public HealthProfile getByUserId(Long userId) {
        return lambdaQuery().eq(HealthProfile::getUserId, userId).one();
    }
}
