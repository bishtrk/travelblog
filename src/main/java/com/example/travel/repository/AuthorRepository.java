package com.example.travel.repository;

import com.example.travel.model.Author;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AuthorRepository extends MongoRepository<Author, String> {
    List<Author> findByWebsiteAndLanguageCode(String websiteName, String languageCode);
    // For random selection, you'd just do findAll() or findByLanguageCode(...) then pick random in service
}
