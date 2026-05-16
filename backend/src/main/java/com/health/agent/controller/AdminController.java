package com.health.agent.controller;

import com.health.agent.entity.*;
import com.health.agent.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    @Autowired private UserService userService;
    @Autowired private HealthProfileService healthProfileService;
    @Autowired private VitalSignsBasicService basicService;
    @Autowired private VitalSignsSleepService sleepService;
    @Autowired private VitalSignsDietService dietService;
    @Autowired private VitalSignsExerciseService exerciseService;
    @Autowired private HealthStatsService healthStatsService;

    @GetMapping("/users")
    public List<User> getUsers() {
        List<User> users = userService.list();
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.count());
        stats.put("totalProfiles", healthProfileService.count());

        long total = basicService.count() + sleepService.count() + dietService.count() + exerciseService.count();
        stats.put("totalRecords", total);

        Map<String, Long> categoryCount = new HashMap<>();
        categoryCount.put("basic", basicService.count());
        categoryCount.put("sleep", sleepService.count());
        categoryCount.put("diet", dietService.count());
        categoryCount.put("exercise", exerciseService.count());
        stats.put("categoryCount", categoryCount);

        long abnormal = basicService.lambdaQuery()
            .and(w -> w
                .lt(VitalSignsBasic::getHeartRate, 60).or()
                .gt(VitalSignsBasic::getHeartRate, 100).or()
                .ge(VitalSignsBasic::getSystolicPressure, 140).or()
                .gt(VitalSignsBasic::getBloodSugar, new java.math.BigDecimal("6.1"))
            ).count();
        stats.put("abnormalCount", abnormal);
        return stats;
    }

    @GetMapping("/users/{userId}/profile")
    public HealthProfile getUserProfile(@PathVariable Long userId) {
        return healthProfileService.getByUserId(userId);
    }

    @GetMapping("/users/{userId}/vitals")
    public List<?> getUserVitals(
            @PathVariable Long userId,
            @RequestParam(required = false) String category) {
        return switch (category != null ? category : "") {
            case "basic" -> basicService.lambdaQuery()
                .eq(VitalSignsBasic::getUserId, userId).orderByDesc(VitalSignsBasic::getRecordDate).list();
            case "sleep" -> sleepService.lambdaQuery()
                .eq(VitalSignsSleep::getUserId, userId).orderByDesc(VitalSignsSleep::getRecordDate).list();
            case "diet" -> dietService.lambdaQuery()
                .eq(VitalSignsDiet::getUserId, userId).orderByDesc(VitalSignsDiet::getRecordDate).list();
            case "exercise" -> exerciseService.lambdaQuery()
                .eq(VitalSignsExercise::getUserId, userId).orderByDesc(VitalSignsExercise::getRecordDate).list();
            default -> {
                List<Map<String, Object>> all = new ArrayList<>();
                basicService.lambdaQuery().eq(VitalSignsBasic::getUserId, userId)
                    .orderByDesc(VitalSignsBasic::getRecordDate).list()
                    .forEach(r -> { Map<String, Object> m = toMap(r); m.put("category", "basic"); all.add(m); });
                sleepService.lambdaQuery().eq(VitalSignsSleep::getUserId, userId)
                    .orderByDesc(VitalSignsSleep::getRecordDate).list()
                    .forEach(r -> { Map<String, Object> m = toMap(r); m.put("category", "sleep"); all.add(m); });
                dietService.lambdaQuery().eq(VitalSignsDiet::getUserId, userId)
                    .orderByDesc(VitalSignsDiet::getRecordDate).list()
                    .forEach(r -> { Map<String, Object> m = toMap(r); m.put("category", "diet"); all.add(m); });
                exerciseService.lambdaQuery().eq(VitalSignsExercise::getUserId, userId)
                    .orderByDesc(VitalSignsExercise::getRecordDate).list()
                    .forEach(r -> { Map<String, Object> m = toMap(r); m.put("category", "exercise"); all.add(m); });
                all.sort((a, b) -> b.get("recordDate").toString().compareTo(a.get("recordDate").toString()));
                yield all;
            }
        };
    }

    @GetMapping("/users/{userId}/stats")
    public Map<String, Object> getUserStats(@PathVariable Long userId) {
        return healthStatsService.getUserStats(userId);
    }

    @GetMapping("/vitals/summary")
    public List<Map<String, Object>> getVitalsSummary() {
        List<User> users = userService.list();
        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", u.getId());
            item.put("username", u.getUsername());
            HealthProfile profile = healthProfileService.getByUserId(u.getId());
            item.put("profile", profile);
            VitalSignsBasic latest = basicService.lambdaQuery()
                .eq(VitalSignsBasic::getUserId, u.getId())
                .orderByDesc(VitalSignsBasic::getRecordDate)
                .last("LIMIT 1").one();
            item.put("latestVital", latest);
            result.add(item);
        }
        return result;
    }

    @DeleteMapping("/users/{userId}")
    public boolean deleteUser(@PathVariable Long userId) {
        return userService.removeById(userId);
    }

    private Map<String, Object> toMap(Object obj) {
        Map<String, Object> m = new LinkedHashMap<>();
        if (obj instanceof VitalSignsBasic r) {
            m.put("id", r.getId()); m.put("userId", r.getUserId());
            m.put("recordDate", r.getRecordDate()); m.put("heartRate", r.getHeartRate());
            m.put("systolicPressure", r.getSystolicPressure()); m.put("diastolicPressure", r.getDiastolicPressure());
            m.put("bloodSugar", r.getBloodSugar()); m.put("weight", r.getWeight());
            m.put("temperature", r.getTemperature()); m.put("notes", r.getNotes());
        } else if (obj instanceof VitalSignsSleep r) {
            m.put("id", r.getId()); m.put("userId", r.getUserId());
            m.put("recordDate", r.getRecordDate()); m.put("sleepHours", r.getSleepHours());
            m.put("sleepQuality", r.getSleepQuality()); m.put("wakeCount", r.getWakeCount());
            m.put("notes", r.getNotes());
        } else if (obj instanceof VitalSignsDiet r) {
            m.put("id", r.getId()); m.put("userId", r.getUserId());
            m.put("recordDate", r.getRecordDate()); m.put("calories", r.getCalories());
            m.put("waterIntake", r.getWaterIntake()); m.put("mealCount", r.getMealCount());
            m.put("protein", r.getProtein()); m.put("carbs", r.getCarbs()); m.put("fat", r.getFat());
            m.put("notes", r.getNotes());
        } else if (obj instanceof VitalSignsExercise r) {
            m.put("id", r.getId()); m.put("userId", r.getUserId());
            m.put("recordDate", r.getRecordDate()); m.put("exerciseDictId", r.getExerciseDictId());
            m.put("exerciseName", r.getExerciseName()); m.put("exerciseDuration", r.getDuration());
            m.put("exerciseIntensity", r.getIntensity()); m.put("caloriesBurned", r.getCaloriesBurned());
            m.put("notes", r.getNotes());
        }
        return m;
    }
}
