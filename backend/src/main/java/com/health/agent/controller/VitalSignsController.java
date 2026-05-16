package com.health.agent.controller;

import com.health.agent.entity.*;
import com.health.agent.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/vital-signs")
@CrossOrigin
public class VitalSignsController {

    @Autowired private VitalSignsBasicService basicService;
    @Autowired private VitalSignsSleepService sleepService;
    @Autowired private VitalSignsDietService dietService;
    @Autowired private VitalSignsExerciseService exerciseService;

    @PostMapping
    public boolean add(@RequestBody Map<String, Object> body) {
        String category = (String) body.get("category");
        if (category == null) return false;

        switch (category) {
            case "basic" -> {
                VitalSignsBasic r = mapToBasic(body);
                return basicService.save(r);
            }
            case "sleep" -> {
                VitalSignsSleep r = mapToSleep(body);
                return sleepService.save(r);
            }
            case "diet" -> {
                VitalSignsDiet r = mapToDiet(body);
                return dietService.save(r);
            }
            case "exercise" -> {
                VitalSignsExercise r = mapToExercise(body);
                return exerciseService.save(r);
            }
            default -> { return false; }
        }
    }

    @GetMapping("/user/{userId}")
    public List<?> getByUser(
            @PathVariable Long userId,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {

        if (startDate == null) startDate = LocalDate.now().minusMonths(1);
        if (endDate == null) endDate = LocalDate.now();

        return switch (category != null ? category : "") {
            case "basic" -> basicService.getByUserIdAndDateRange(userId, startDate, endDate);
            case "sleep" -> sleepService.getByUserIdAndDateRange(userId, startDate, endDate);
            case "diet" -> dietService.getByUserIdAndDateRange(userId, startDate, endDate);
            case "exercise" -> exerciseService.getByUserIdAndDateRange(userId, startDate, endDate);
            default -> {
                // 返回全部，统一包装成带 category 字段的 Map 列表
                List<Map<String, Object>> all = new ArrayList<>();
                basicService.getByUserIdAndDateRange(userId, startDate, endDate)
                    .forEach(r -> all.add(toMap(r, "basic")));
                sleepService.getByUserIdAndDateRange(userId, startDate, endDate)
                    .forEach(r -> all.add(toMap(r, "sleep")));
                dietService.getByUserIdAndDateRange(userId, startDate, endDate)
                    .forEach(r -> all.add(toMap(r, "diet")));
                exerciseService.getByUserIdAndDateRange(userId, startDate, endDate)
                    .forEach(r -> all.add(toMap(r, "exercise")));
                all.sort((a, b) -> b.get("recordDate").toString().compareTo(a.get("recordDate").toString()));
                yield all;
            }
        };
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id, @RequestParam String category) {
        return switch (category) {
            case "basic" -> basicService.removeById(id);
            case "sleep" -> sleepService.removeById(id);
            case "diet" -> dietService.removeById(id);
            case "exercise" -> exerciseService.removeById(id);
            default -> false;
        };
    }

    // ---- 映射辅助方法 ----

    private VitalSignsBasic mapToBasic(Map<String, Object> m) {
        VitalSignsBasic r = new VitalSignsBasic();
        r.setUserId(toLong(m.get("userId")));
        r.setRecordDate(toDate(m.get("recordDate")));
        r.setHeartRate(toInt(m.get("heartRate")));
        r.setSystolicPressure(toInt(m.get("systolicPressure")));
        r.setDiastolicPressure(toInt(m.get("diastolicPressure")));
        r.setBloodSugar(toBigDecimal(m.get("bloodSugar")));
        r.setWeight(toBigDecimal(m.get("weight")));
        r.setTemperature(toBigDecimal(m.get("temperature")));
        r.setNotes((String) m.get("notes"));
        return r;
    }

    private VitalSignsSleep mapToSleep(Map<String, Object> m) {
        VitalSignsSleep r = new VitalSignsSleep();
        r.setUserId(toLong(m.get("userId")));
        r.setRecordDate(toDate(m.get("recordDate")));
        r.setSleepHours(toBigDecimal(m.get("sleepHours")));
        r.setSleepQuality(toInt(m.get("sleepQuality")));
        r.setWakeCount(toInt(m.get("wakeCount")));
        r.setNotes((String) m.get("notes"));
        return r;
    }

    private VitalSignsDiet mapToDiet(Map<String, Object> m) {
        VitalSignsDiet r = new VitalSignsDiet();
        r.setUserId(toLong(m.get("userId")));
        r.setRecordDate(toDate(m.get("recordDate")));
        r.setCalories(toInt(m.get("calories")));
        r.setWaterIntake(toBigDecimal(m.get("waterIntake")));
        r.setMealCount(toInt(m.get("mealCount")));
        r.setProtein(toBigDecimal(m.get("protein")));
        r.setCarbs(toBigDecimal(m.get("carbs")));
        r.setFat(toBigDecimal(m.get("fat")));
        r.setNotes((String) m.get("notes"));
        return r;
    }

    private VitalSignsExercise mapToExercise(Map<String, Object> m) {
        VitalSignsExercise r = new VitalSignsExercise();
        r.setUserId(toLong(m.get("userId")));
        r.setRecordDate(toDate(m.get("recordDate")));
        r.setExerciseDictId(toLong(m.get("exerciseDictId")));
        r.setExerciseName((String) m.get("exerciseName"));
        r.setDuration(toInt(m.get("exerciseDuration")));
        r.setIntensity((String) m.get("exerciseIntensity"));
        r.setCaloriesBurned(toInt(m.get("caloriesBurned")));
        r.setNotes((String) m.get("notes"));
        return r;
    }

    private Map<String, Object> toMap(Object obj, String category) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("category", category);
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

    // ---- 类型转换工具 ----

    private Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); } catch (Exception e) { return null; }
    }

    private Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.intValue();
        try { return Integer.parseInt(v.toString()); } catch (Exception e) { return null; }
    }

    private java.math.BigDecimal toBigDecimal(Object v) {
        if (v == null) return null;
        try { return new java.math.BigDecimal(v.toString()); } catch (Exception e) { return null; }
    }

    private LocalDate toDate(Object v) {
        if (v == null) return LocalDate.now();
        try { return LocalDate.parse(v.toString()); } catch (Exception e) { return LocalDate.now(); }
    }
}
