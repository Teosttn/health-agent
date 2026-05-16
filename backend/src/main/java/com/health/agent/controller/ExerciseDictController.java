package com.health.agent.controller;

import com.health.agent.entity.ExerciseDict;
import com.health.agent.service.ExerciseDictService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin
public class ExerciseDictController {

    @Autowired
    private ExerciseDictService exerciseDictService;

    // C端：获取启用的运动列表
    @GetMapping("/api/exercise-dict")
    public List<ExerciseDict> getEnabled() {
        return exerciseDictService.getEnabled();
    }

    // 后台：获取全部
    @GetMapping("/api/admin/exercise-dict")
    public List<ExerciseDict> getAll() {
        return exerciseDictService.lambdaQuery()
            .orderByAsc(ExerciseDict::getSortOrder)
            .list();
    }

    // 后台：新增
    @PostMapping("/api/admin/exercise-dict")
    public boolean add(@RequestBody ExerciseDict dict) {
        return exerciseDictService.save(dict);
    }

    // 后台：编辑
    @PutMapping("/api/admin/exercise-dict/{id}")
    public boolean update(@PathVariable Long id, @RequestBody ExerciseDict dict) {
        dict.setId(id);
        return exerciseDictService.updateById(dict);
    }

    // 后台：删除
    @DeleteMapping("/api/admin/exercise-dict/{id}")
    public boolean delete(@PathVariable Long id) {
        return exerciseDictService.removeById(id);
    }
}
