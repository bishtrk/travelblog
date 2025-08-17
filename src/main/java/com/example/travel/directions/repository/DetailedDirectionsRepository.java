package com.example.travel.directions.repository;

import com.example.travel.directions.model.DetailedDirections;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DetailedDirectionsRepository extends MongoRepository<DetailedDirections, String> {
    // Basic CRUD methods
}
