package com.example.travel.repository;

import com.example.travel.model.Container;
import com.example.travel.model.Destination;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ContainerRepository extends MongoRepository<Container, String> {
    Optional<Container> findByUbId(String ubId);

    List<Container> findByParentUbId(String parentUbId);

    // If you do need a findByName method:
    // Optional<Destination> findByName(String name);
}
