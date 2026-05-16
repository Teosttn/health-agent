package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.ExerciseDict;
import com.health.agent.mapper.ExerciseDictMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ExerciseDictService extends ServiceImpl<ExerciseDictMapper, ExerciseDict> {

    public List<ExerciseDict> getEnabled() {
        return lambdaQuery()
            .eq(ExerciseDict::getEnabled, 1)
            .orderByAsc(ExerciseDict::getSortOrder)
            .list();
    }
}
