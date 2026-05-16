package com.health.agent.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.health.agent.entity.KnowledgeBase;
import com.health.agent.mapper.KnowledgeBaseMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class KnowledgeBaseService extends ServiceImpl<KnowledgeBaseMapper, KnowledgeBase> {

    public List<KnowledgeBase> searchByKeyword(String keyword) {
        return lambdaQuery()
            .like(KnowledgeBase::getDiseaseName, keyword)
            .or()
            .like(KnowledgeBase::getSymptoms, keyword)
            .list();
    }
}
