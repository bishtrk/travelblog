package com.example.travel.repository;

import com.example.travel.model.Tag;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TagRepository extends MongoRepository<Tag, String> {
    Optional<Tag> findByUbId(String tagUbId);
}
