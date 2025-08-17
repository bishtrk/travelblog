package com.example.travel.repository;

import com.example.travel.model.Category;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface CategoryRepository extends MongoRepository<Category, String> {
    Optional<Category> findByUbId(String catUbId);

    // Possibly findByNameAndWebsiteId, etc.
}
