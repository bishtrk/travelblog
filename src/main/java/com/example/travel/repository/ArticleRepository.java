package com.example.travel.repository;

import com.example.travel.model.Article;
import org.springframework.data.mongodb.repository.MongoRepository;// Example repository
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.List;
import java.util.Optional;

@RepositoryRestResource
public interface ArticleRepository extends MongoRepository<Article, String> {
    Optional<Article> findByArticleHeaderId(String id);

    Optional<Article> findByArticleHeaderIdAndLanguageCode(String id, String languageCode);

//    List<Article> findByDestinationId(String destinationId);
    // e.g. List<Article> findByArticleHeaderId(String articleHeaderId);

}

