package com.example.travel.repository;

import com.example.travel.model.ArticleHeader;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ArticleHeaderRepository extends MongoRepository<ArticleHeader, String> {
    Optional<ArticleHeader> findByUbId(String ubId);
    // Custom query methods if needed
}
