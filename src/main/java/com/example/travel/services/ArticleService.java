package com.example.travel.services;

import com.example.travel.model.Article;
import com.example.travel.model.enums.ArticleStatus;
import com.example.travel.repository.ArticleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ArticleService {

    @Autowired
    private ArticleRepository articleRepository;

 //   @Autowired
   // private ArticleMapper articleMapper; // if you have a mapper

    public Article publishArticle(String id) {
        Article article = articleRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Article not found: " + id));
        article.setStatus(ArticleStatus.PUBLISHED);
        article.setPublishedDate(LocalDateTime.now());
        return articleRepository.save(article);
    }
}
