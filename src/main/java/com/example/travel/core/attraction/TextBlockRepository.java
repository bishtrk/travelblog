package com.example.travel.core.attraction;


import com.example.travel.model.TextBlock;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TextBlockRepository extends MongoRepository<TextBlock, String> {
    Optional<TextBlock> findByUbId(String ubId);
    // Custom query methods if needed

}