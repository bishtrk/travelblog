package com.example.travel.posts;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

@Slf4j
@Service
public class UrlParsingService {

    public String findDestinationFromPostUrl(String url) {
        Pattern pattern = Pattern.compile("things-to-do-in-(.+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            String destinationName = matcher.group(1).replaceAll("/", "").replace('-', ' ');
            return destinationName;
        } else {
            log.error("'Destination is blank as things-to-do-in' not found in the URL: " + url);
            return "";
        }
    }
}