package com.health.agent.controller;

import com.health.agent.entity.SystemConfig;
import com.health.agent.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/config")
@CrossOrigin
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping
    public List<SystemConfig> getAllConfigs() {
        return systemConfigService.list();
    }

    @GetMapping("/{key}")
    public Map<String, Object> getConfig(@PathVariable String key) {
        String value = systemConfigService.getConfigValue(key);
        Map<String, Object> result = new HashMap<>();
        result.put("key", key);
        result.put("value", value);
        return result;
    }

    @PostMapping
    public Map<String, Object> saveConfig(@RequestBody Map<String, String> request) {
        String key = request.get("key");
        String value = request.get("value");
        String description = request.get("description");

        boolean success = systemConfigService.saveOrUpdateConfig(key, value, description);

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "配置保存成功" : "配置保存失败");
        return result;
    }

    @DeleteMapping("/{key}")
    public Map<String, Object> deleteConfig(@PathVariable String key) {
        boolean success = systemConfigService.lambdaUpdate()
                .eq(SystemConfig::getConfigKey, key)
                .remove();

        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "配置删除成功" : "配置删除失败");
        return result;
    }
}
