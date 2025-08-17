package com.example.travel.directions.repository;


import com.example.travel.directions.model.DirectionSummary;
import org.springframework.data.mongodb.repository.MongoRepository;


public interface DirectionSummaryRepository extends MongoRepository<DirectionSummary, String> {
    // Basic CRUD methods

    // Example custom query method:
    DirectionSummary findByOriginNameAndDestinationName(String originName, String destinationName);

}

