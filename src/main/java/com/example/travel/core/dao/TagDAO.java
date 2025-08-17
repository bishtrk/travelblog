package com.example.travel.core.dao;

import com.example.travel.model.Tag;
import com.example.travel.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@RequiredArgsConstructor
@Component
public class TagDAO {

    private final TagRepository tagRepository;

    private Tag findOrCreateTag(String website,
                                 String tagName) {
        String tagUbId = website + "_" + formatUbId(tagName);
        Optional<Tag> existing = tagRepository.findByUbId(tagUbId);
        if (existing.isPresent()) {
                insertNewTag(tagUbId, tagName, website);
                Tag t = existing.get();
                t.setName(tagName);
                t.setUpdatedAt(LocalDateTime.now());
                return tagRepository.save(t);
        } else {
            return insertNewTag(tagUbId, tagName, website);
        }
    }

    private Tag insertNewTag(String ubId, String name, String website) {
        Tag t = new Tag();
        t.setUbId(ubId);
        t.setName(name);
        t.setWebsite(website);
        t.setCreatedAt(LocalDateTime.now());
        t.setUpdatedAt(LocalDateTime.now());
        return tagRepository.save(t);
    }

    private String formatUbId(String input) {
        if (input == null) return "";
        return input.toLowerCase().replaceAll("\\s+", "-");
    }

}
