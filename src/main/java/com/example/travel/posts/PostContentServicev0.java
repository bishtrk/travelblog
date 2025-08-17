package com.example.travel.posts;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.util.CollectionUtils;

@Slf4j
@Service
public class PostContentServicev0 {

    private static final Random RANDOM = new java.util.Random();

    public String getPostTitle(String postTitle, Map<String, Object> postSpecificDict, Integer ctr) {
        String postSuffix = getPostSuffix(postSpecificDict);
        String itemCtr = Optional.ofNullable(ctr)
                .filter(c -> c != 0)
                .map(String::valueOf)
                .orElse("");
        String titlePrefix = getPostPrefix(postSpecificDict);

        // Ensure prefix is surrounded by spaces if not empty
        String prefixedTitle = (!titlePrefix.isEmpty() ? " " + titlePrefix + " " : "") + postTitle;

        // Append suffix if not empty
        String finalTitle = itemCtr + prefixedTitle + (!postSuffix.isEmpty() ? " - " + postSuffix : "");

        return finalTitle.trim();
    }

    private String getPostSuffix(Map<String, Object> postSpecificDict) {
        if (postSpecificDict.containsKey("postTitleSuffix")) {
            List<String> suffixList = (List<String>) postSpecificDict.get("postTitleSuffix");
            if (!CollectionUtils.isEmpty(suffixList)) {
                return suffixList.get(RANDOM.nextInt(suffixList.size())).trim();
            }
        }
        return "";
    }

    private String getPostPrefix(Map<String, Object> postSpecificDict) {
        if (postSpecificDict.containsKey("postTitlePrefix")) {
            List<String> prefixList = (List<String>) postSpecificDict.get("postTitlePrefix");
            if (!CollectionUtils.isEmpty(prefixList)) {
                return prefixList.get(RANDOM.nextInt(prefixList.size())).trim();
            }
        }
        return "";
    }
}