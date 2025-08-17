package com.example.travel.repository;

import com.example.travel.core.enums.PostType;
import com.example.travel.model.Interlinking;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface InterlinkingRepository extends MongoRepository<Interlinking, String> {

    // Find by unique triple
    Optional<Interlinking> findBySourceDestAndWebsiteAndPostType(String sourceDest, String website, PostType postType);
}

