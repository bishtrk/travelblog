package com.example.travel.controller;

import com.example.travel.model.ArticleHeader;

import com.example.travel.services.ArticleHeaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/article-headers")
public class ArticleHeaderController {

/*    @Autowired
    private ArticleHeaderService articleHeaderService;

    @GetMapping
    public List<ArticleHeader> getAll() {
        return articleHeaderService.findAll();
    }

    @GetMapping("/{id}")
    public ArticleHeader getById(@PathVariable String id) {
        return articleHeaderService.findById(id)
                .orElseThrow(() -> new RuntimeException("ArticleHeader not found: " + id));
    }

    @PostMapping
    public ArticleHeader create(@RequestBody ArticleHeader articleHeader) {
        return articleHeaderService.create(articleHeader);
    }

    @PutMapping("/{id}")
    public ArticleHeader update(@PathVariable String id, @RequestBody ArticleHeader updated) {
        return articleHeaderService.update(id, updated);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        articleHeaderService.delete(id);
    }*/
}

