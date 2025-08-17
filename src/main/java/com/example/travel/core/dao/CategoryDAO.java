package com.example.travel.core.dao;

import com.example.travel.model.Category;
import com.example.travel.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CategoryDAO {

    private final CategoryRepository categoryRepository;

    private Category findOrCreateCategory(String website,
                                      String categoryName) {
        // Suppose Category has fields: name, website, ubId, etc.
        // You might build ubId = website + "_" + categoryName
        String catUbId = website + "_" + formatUbId(categoryName);
        Optional<Category> existing = categoryRepository.findByUbId(catUbId);
        if (existing.isPresent()) {
                Category c = existing.get();
                if(c.getName().equalsIgnoreCase(categoryName))
                    return existing.get();
                c.setName(categoryName);
                c.setUpdatedAt(LocalDateTime.now());
                return categoryRepository.save(c);
        } else {
            return insertNewCategory(catUbId, categoryName, website);
        }
    }

    private Category insertNewCategory(String ubId, String name, String website) {
        Category c = new Category();
        c.setUbId(ubId);
        c.setName(name);
        c.setWebsite(website);
        c.setCreatedAt(LocalDateTime.now());
        c.setUpdatedAt(LocalDateTime.now());
        return categoryRepository.save(c);
    }

    private String formatUbId(String input) {
        if (input == null) return "";
        return input.toLowerCase().replaceAll("\\s+", "-");
    }
}
