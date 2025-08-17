package com.example.travel.controller;

import com.example.travel.model.Article;

import com.example.travel.services.ArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

/*    @Autowired
    private ArticleService articleService;

    @GetMapping
    public List<Article> getAll() {
        return articleService.findAll();
    }

    @GetMapping("/{id}")
    public Article getById(@PathVariable String id) {
        return articleService.findById(id)
                .orElseThrow(() -> new RuntimeException("Article not found: " + id));
    }

    @PostMapping
    public Article create(@RequestBody Article article) {
        return articleService.create(article);
    }

    @PutMapping("/{id}")
    public Article update(@PathVariable String id, @RequestBody Article updated) {
        return articleService.update(id, updated);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        articleService.delete(id);
    }*/
}

