package com.example.travel.repository;

import com.example.travel.model.AttractionHeader;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AttractionHeaderRepository extends MongoRepository<AttractionHeader, String> {
    List<AttractionHeader> findByDestinationId(String destinationId);

    Optional<AttractionHeader> findByUbId(String ubId);
}
