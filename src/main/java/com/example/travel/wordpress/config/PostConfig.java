package com.example.travel.wordpress.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "post.config")
@Data
public class PostConfig {

    private int daysInFuture;
    private int daysInFutureFromDay;
    private String title;
    private String postBody;

}