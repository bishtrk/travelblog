package com.example.travel.core.enums;

import lombok.Getter;

import java.util.Arrays;

@Getter
public enum Website {

    MY_TRAVEL_BLOG(
        "MyTravelBlog",
        "http://localhost:10004",
        "user",
        "pass",
            5),
    OTHER_TRAVEL_SITE(
        "OtherTravelSite",
        "othertravel.com",
        "other_admin",
        "other_pwd",
            5);

    private final String websiteName;
    private final String domain;
    private final String username;
    private final String password;
    private final Integer maxPostsPerDay;

    Website(String websiteName, String domain, String username, String password, Integer maxPostsPerDay) {
        this.websiteName = websiteName;
        this.domain = domain;
        this.username = username;
        this.password = password;
        this.maxPostsPerDay = maxPostsPerDay;
    }

    /**
     * Find a config by websiteName, or return null if not found.
     */
    public static Website getByWebsiteName(String websiteName) {
        return Arrays.stream(values())
            .filter(cfg -> cfg.websiteName.equalsIgnoreCase(websiteName))
            .findFirst()
            .orElse(null);
    }
}
