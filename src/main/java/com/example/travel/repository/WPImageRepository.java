package com.example.travel.repository;

import com.example.travel.model.WPImage;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface WPImageRepository extends MongoRepository<WPImage, String> {
}
