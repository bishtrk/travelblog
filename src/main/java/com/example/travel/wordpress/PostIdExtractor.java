package com.example.travel.wordpress;

import java.net.URI;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.http.HttpHeaders;

public class PostIdExtractor {

    public static String extractPostIdFromLinks(HttpHeaders headers) {
        List<String> alternateLinks = headers.get(HttpHeaders.LINK);

        if (alternateLinks != null) {
            for (String link : alternateLinks) {
                String url = extractUrlFromLinkHeader(link, "alternate");
                if (url != null) {
                    Pattern pattern = Pattern.compile("/(\\d+)$");
                    Matcher matcher = pattern.matcher(url);
                    if (matcher.find()) {
                        return matcher.group(1);
                    }
                }
            }
        }
        return null;
    }

    private static String extractUrlFromLinkHeader(String linkHeader, String relType) {
        String[] parts = linkHeader.split(",");
        for (String part : parts) {
            String[] sections = part.split(";");
            if (sections.length > 1 && sections[1].contains("rel=\"" + relType + "\"")) {
                return sections[0].trim().replace("<", "").replace(">", "");
            }
        }
        return null;
    }
}

