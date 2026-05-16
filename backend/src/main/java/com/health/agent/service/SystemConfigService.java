package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.SystemConfig;
import com.health.agent.mapper.SystemConfigMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SystemConfigService extends ServiceImpl<SystemConfigMapper, SystemConfig> implements IService<SystemConfig> {

    public String getConfigValue(String key) {
        SystemConfig config = lambdaQuery()
                .eq(SystemConfig::getConfigKey, key)
                .one();
        return config != null ? config.getConfigValue() : null;
    }

    public boolean saveOrUpdateConfig(String key, String value, String description) {
        SystemConfig existing = lambdaQuery()
                .eq(SystemConfig::getConfigKey, key)
                .one();

        if (existing != null) {
            existing.setConfigValue(value);
            existing.setUpdateTime(LocalDateTime.now());
            if (description != null) {
                existing.setDescription(description);
            }
            return updateById(existing);
        } else {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setDescription(description);
            config.setCreateTime(LocalDateTime.now());
            config.setUpdateTime(LocalDateTime.now());
            return save(config);
        }
    }
}
