package com.health.agent.controller;

import com.health.agent.entity.HealthProfile;
import com.health.agent.service.HealthProfileService;
import com.health.agent.service.HealthStatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/health-profile")
@CrossOrigin
public class HealthProfileController {

    @Autowired
    private HealthProfileService healthProfileService;

    @Autowired
    private HealthStatsService healthStatsService;

    @GetMapping("/{userId}")
    public HealthProfile getProfile(@PathVariable Long userId) {
        return healthProfileService.getByUserId(userId);
    }

    @PostMapping
    public boolean saveProfile(@RequestBody HealthProfile profile) {
        return healthProfileService.saveOrUpdate(profile);
    }

    @GetMapping("/{userId}/stats")
    public Map<String, Object> getStats(@PathVariable Long userId) {
        return healthStatsService.getUserStats(userId);
    }
}
