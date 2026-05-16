package com.health.agent.controller;

import com.health.agent.entity.KnowledgeBase;
import com.health.agent.service.KnowledgeBaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
@CrossOrigin
public class KnowledgeBaseController {

    @Autowired
    private KnowledgeBaseService knowledgeBaseService;

    @GetMapping
    public List<KnowledgeBase> getAll() {
        return knowledgeBaseService.list();
    }

    @GetMapping("/search")
    public List<KnowledgeBase> search(@RequestParam(required = false) String keyword) {
        if (keyword == null || keyword.isBlank()) return knowledgeBaseService.list();
        return knowledgeBaseService.searchByKeyword(keyword);
    }

    @GetMapping("/{id}")
    public KnowledgeBase getById(@PathVariable Long id) {
        return knowledgeBaseService.getById(id);
    }

    @PostMapping
    public boolean add(@RequestBody KnowledgeBase knowledge) {
        return knowledgeBaseService.saveOrUpdate(knowledge);
    }

    @PutMapping("/{id}")
    public boolean update(@PathVariable Long id, @RequestBody KnowledgeBase knowledge) {
        knowledge.setId(id);
        return knowledgeBaseService.updateById(knowledge);
    }

    @DeleteMapping("/{id}")
    public boolean delete(@PathVariable Long id) {
        return knowledgeBaseService.removeById(id);
    }
}
