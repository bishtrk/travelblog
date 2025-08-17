package com.example.travel.directions.repository;

import com.example.travel.directions.model.Directions;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DirectionsRepository extends MongoRepository<Directions, String> {
    // You get basic CRUD methods for free (save, findById, findAll, deleteById, etc.)
}

