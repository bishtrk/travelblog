package com.example.travel.controller;

import com.example.travel.model.ArticleHeader;
import com.example.travel.services.ArticleHeaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/article-headers")
public class ArticleHeaderPartialUpdateController {

    @Autowired
    private ArticleHeaderService articleHeaderService;

    // We'll do a PATCH to differentiate from the standard PUT
    @PatchMapping("/{id}")
    public ArticleHeader partialUpdate(
            @PathVariable String id,
            @RequestBody ArticleHeader source // same entity
    ) {
        return articleHeaderService.partialUpdate(id, source);
    }
}
