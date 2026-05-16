package com.health.agent.service;

import com.health.agent.entity.VitalSignsExercise;
import com.health.agent.entity.VitalSignsSleep;
import com.health.agent.entity.VitalSignsDiet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class HealthStatsService {

    @Autowired
    private VitalSignsExerciseService exerciseService;

    @Autowired
    private VitalSignsSleepService sleepService;

    @Autowired
    private VitalSignsDietService dietService;

    public Map<String, Object> getUserStats(Long userId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(6);

        List<VitalSignsExercise> exercises = exerciseService.getByUserIdAndDateRange(userId, start, end);
        List<VitalSignsSleep> sleeps = sleepService.getByUserIdAndDateRange(userId, start, end);
        List<VitalSignsDiet> diets = dietService.getByUserIdAndDateRange(userId, start, end);

        Map<String, Object> stats = new HashMap<>();

        // 运动统计
        long exerciseDays = exercises.stream()
            .map(VitalSignsExercise::getRecordDate)
            .distinct().count();
        int totalExerciseMinutes = exercises.stream()
            .mapToInt(e -> e.getDuration() != null ? e.getDuration() : 0)
            .sum();
        int totalCaloriesBurned = exercises.stream()
            .mapToInt(e -> e.getCaloriesBurned() != null ? e.getCaloriesBurned() : 0)
            .sum();

        stats.put("exerciseDays", exerciseDays);
        stats.put("totalExerciseMinutes", totalExerciseMinutes);
        stats.put("totalCaloriesBurned", totalCaloriesBurned);

        // 睡眠统计（近7天）
        if (!sleeps.isEmpty()) {
            double avgSleepHours = sleeps.stream()
                .filter(s -> s.getSleepHours() != null)
                .mapToDouble(s -> s.getSleepHours().doubleValue())
                .average().orElse(0);
            double avgSleepQuality = sleeps.stream()
                .filter(s -> s.getSleepQuality() != null)
                .mapToInt(VitalSignsSleep::getSleepQuality)
                .average().orElse(0);
            stats.put("avgSleepHours", BigDecimal.valueOf(avgSleepHours).setScale(1, RoundingMode.HALF_UP));
            stats.put("avgSleepQuality", BigDecimal.valueOf(avgSleepQuality).setScale(1, RoundingMode.HALF_UP));
        } else {
            stats.put("avgSleepHours", null);
            stats.put("avgSleepQuality", null);
        }

        // 饮食统计（近7天日均热量）
        if (!diets.isEmpty()) {
            double avgDailyCalories = diets.stream()
                .filter(d -> d.getCalories() != null)
                .mapToInt(VitalSignsDiet::getCalories)
                .average().orElse(0);
            stats.put("avgDailyCalories", (int) Math.round(avgDailyCalories));
        } else {
            stats.put("avgDailyCalories", null);
        }

        return stats;
    }
}
