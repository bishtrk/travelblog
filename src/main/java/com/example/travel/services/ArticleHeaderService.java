package com.example.travel.services;

import com.example.travel.mapper.ArticleHeaderMapper;
import com.example.travel.model.ArticleHeader;
import com.example.travel.repository.ArticleHeaderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ArticleHeaderService {

    @Autowired
    private ArticleHeaderRepository articleHeaderRepository;

    @Autowired
    private ArticleHeaderMapper articleHeaderMapper;

    public ArticleHeader partialUpdate(String id, ArticleHeader source) {
        ArticleHeader target = articleHeaderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("ArticleHeader not found: " + id));

        // Merge non-null fields
        articleHeaderMapper.updateArticleHeader(source, target);

        // Possibly update timestamps
        target.setUpdatedAt(LocalDateTime.now());

        return articleHeaderRepository.save(target);
    }
}

