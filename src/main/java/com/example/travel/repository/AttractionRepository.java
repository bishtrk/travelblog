package com.example.travel.repository;

import com.example.travel.model.Attraction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AttractionRepository extends MongoRepository<Attraction, String> {
    List<Attraction> findByAttractionHeaderIdAndLanguageCode(String attractionHeaderId, String languageCode);

    Optional<Attraction> findByUbId(String ubId);
}
