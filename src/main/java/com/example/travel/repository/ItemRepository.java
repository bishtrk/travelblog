package com.example.travel.repository;

import com.example.travel.model.Attraction;
import com.example.travel.model.Item;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends MongoRepository<Item, String> {


    List<Item> findByContainerId(String containerId);

    Optional<Item> findByUbId(String ubId);

}
