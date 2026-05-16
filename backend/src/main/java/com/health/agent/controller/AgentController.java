package com.health.agent.controller;

import com.health.agent.entity.HealthProfile;
import com.health.agent.entity.VitalSigns;
import com.health.agent.service.HealthAgentService;
import com.health.agent.service.HealthProfileService;
import com.health.agent.service.VitalSignsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@CrossOrigin
public class AgentController {

    @Autowired
    private HealthAgentService healthAgentService;

    @Autowired
    private HealthProfileService healthProfileService;

    @Autowired
    private VitalSignsService vitalSignsService;

    @PostMapping("/analyze-profile")
    public Map<String, Object> analyzeProfile(@RequestBody Map<String, Object> body) {
        Map<String, Object> result = new HashMap<>();
        // 支持直接传档案数据，或传 userId 自动查
        Object userIdObj = body.get("userId");
        if (userIdObj != null) {
            Long userId = ((Number) userIdObj).longValue();
            HealthProfile profile = healthProfileService.getByUserId(userId);
            if (profile == null) {
                result.put("analysis", "请先完善您的健康档案，以便进行风险评估。");
                return result;
            }
            Map<String, Object> profileData = new HashMap<>();
            profileData.put("name", profile.getName());
            profileData.put("age", profile.getAge());
            profileData.put("gender", profile.getGender());
            profileData.put("medicalHistory", profile.getMedicalHistory());
            profileData.put("familyHistory", profile.getFamilyHistory());
            profileData.put("allergies", profile.getAllergies());
            result.put("analysis", healthAgentService.analyzeHealthProfile(profileData));
        } else {
            result.put("analysis", healthAgentService.analyzeHealthProfile(body));
        }
        return result;
    }

    @PostMapping("/detect-abnormal")
    public Map<String, Object> detectAbnormal(@RequestBody Map<String, Object> vitalSigns) {
        Map<String, Object> result = new HashMap<>();
        result.put("analysis", healthAgentService.detectAbnormal(vitalSigns));
        return result;
    }

    @PostMapping("/health-advice")
    public Map<String, Object> healthAdvice(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        // 支持传 userId 自动查最新体征
        Object userIdObj = data.get("userId");
        if (userIdObj != null && !data.containsKey("vitalSigns")) {
            Long userId = ((Number) userIdObj).longValue();
            VitalSigns latest = vitalSignsService.lambdaQuery()
                .eq(VitalSigns::getUserId, userId)
                .eq(VitalSigns::getCategory, "basic")
                .orderByDesc(VitalSigns::getRecordDate)
                .last("LIMIT 1")
                .one();
            if (latest == null) {
                result.put("advice", "请先录入体征数据以获取个性化建议。");
                return result;
            }
            Map<String, Object> vitalSigns = new HashMap<>();
            vitalSigns.put("heartRate", latest.getHeartRate());
            vitalSigns.put("systolicPressure", latest.getSystolicPressure());
            vitalSigns.put("diastolicPressure", latest.getDiastolicPressure());
            vitalSigns.put("bloodSugar", latest.getBloodSugar());
            vitalSigns.put("weight", latest.getWeight());
            vitalSigns.put("sleepHours", latest.getSleepHours());
            data.put("vitalSigns", vitalSigns);
        }
        result.put("advice", healthAgentService.provideHealthAdvice(data));
        return result;
    }

    @PostMapping("/query-knowledge")
    public Map<String, Object> queryKnowledge(@RequestBody Map<String, Object> request) {
        String query = (String) request.get("query");
        Map<String, Object> result = new HashMap<>();
        result.put("query", query);
        result.put("answer", healthAgentService.queryKnowledge(query));
        return result;
    }

    @GetMapping(value = "/stream-query", produces = "text/event-stream")
    public SseEmitter streamQuery(@RequestParam String query) {
        SseEmitter emitter = new SseEmitter(90000L);

        new Thread(() -> {
            try {
                healthAgentService.streamQueryKnowledge(query, chunk -> {
                    try {
                        emitter.send(SseEmitter.event().data(chunk));
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                });
                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        }).start();

        return emitter;
    }
}
