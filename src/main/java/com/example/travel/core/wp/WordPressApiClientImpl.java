package com.example.travel.core.wp;

import com.example.travel.core.helpers.ArticleHelper;
import com.example.travel.core.dto.wp.*;
import com.example.travel.core.enums.Website;
import com.example.travel.exceptions.NetworkException;
import com.example.travel.exceptions.NonRetryableException;
import com.example.travel.model.Article;
import com.example.travel.model.ArticleHeader;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

@Component
@Slf4j
public class WordPressApiClientImpl implements WordPressApiClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // WP date/time format
    private static final DateTimeFormatter WP_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    // 1) CREATE / FIND Category

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class}, // Retry on 5xx or network
               maxAttempts = 3)
    public Long createCategory(String categoryName, Website website) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) {
            throw new RuntimeException("No WP config found for site " + website.name());
        }
        String url = buildBaseUrl(cfg) + "/categories";

        try {
            WpCategoryTagRequest requestBody = new WpCategoryTagRequest();
            requestBody.setName(categoryName);

            HttpHeaders headers = createAuthHeaders(cfg);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Convert requestBody to JSON
            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<WpCategoryTagResponse> resp = restTemplate.exchange(
                url, HttpMethod.POST, entity, WpCategoryTagResponse.class);

            int statusCode = resp.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300 && resp.getBody() != null) {
                return resp.getBody().getId();
            } else if (statusCode >= 400 && statusCode < 500) {
                // 4xx -> do not retry
                throw new NonRetryableException("4xx error creating category: " + resp);
            } else if (statusCode >= 500) {
                // 5xx -> trigger a retry
                throw new HttpServerErrorException(resp.getStatusCode(), "WP server error");
            }

            log.warn("Unexpected status code: {}, body={}", statusCode, resp.getBody());
        } catch (HttpClientErrorException e) {
            // 4xx thrown by RestTemplate
            throw new NonRetryableException("4xx error: " + e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            // 5xx thrown
            throw e; // triggers retry
        } catch (Exception e) {
            // Possibly a network error or parse error
            throw new NetworkException("Network/other error creating category", e); 
        }
        return null;
    }

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long findCategoryIdByName(String categoryName, Website website) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return null;

        try {
            String encoded = URLEncoder.encode(categoryName, StandardCharsets.UTF_8);
            String url = buildBaseUrl(cfg) + "/categories?search=" + encoded;

            HttpEntity<Void> entity = new HttpEntity<>(createAuthHeaders(cfg));

            ResponseEntity<WpCategoryTagResponse[]> resp = restTemplate.exchange(
                url, HttpMethod.GET, entity, WpCategoryTagResponse[].class);

            int statusCode = resp.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300 && resp.getBody() != null) {
                for (WpCategoryTagResponse cat : resp.getBody()) {
                    if (cat.getName().equalsIgnoreCase(categoryName)) {
                        return cat.getId();
                    }
                }
                return null;
            } else if (statusCode >= 400 && statusCode < 500) {
                throw new NonRetryableException("4xx error searching category: " + resp);
            } else if (statusCode >= 500) {
                throw new HttpServerErrorException(resp.getStatusCode(), "WP server error");
            }
        } catch (HttpClientErrorException e) {
            throw new NonRetryableException("4xx error: " + e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            throw e; 
        } catch (Exception e) {
            throw new NetworkException("Network error finding category", e);
        }
        return null;
    }

    // 2) CREATE / FIND Tag

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long createTag(String tagName, Website website) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return null;

        String url = buildBaseUrl(cfg) + "/tags";
        try {
            WpCategoryTagRequest requestBody = new WpCategoryTagRequest();
            requestBody.setName(tagName);

            HttpHeaders headers = createAuthHeaders(cfg);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
            ResponseEntity<WpCategoryTagResponse> resp = restTemplate.exchange(
                url, HttpMethod.POST, entity, WpCategoryTagResponse.class
            );

            int statusCode = resp.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300 && resp.getBody() != null) {
                return resp.getBody().getId();
            } else if (statusCode >= 400 && statusCode < 500) {
                throw new NonRetryableException("4xx createTag: " + resp);
            } else if (statusCode >= 500) {
                throw new HttpServerErrorException(resp.getStatusCode());
            }
        } catch (HttpClientErrorException e) {
            throw new NonRetryableException(e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            throw e;
        } catch (Exception e) {
            throw new NetworkException("Network error creating tag", e);
        }
        return null;
    }

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long findTagIdByName(String tagName, Website website) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return null;

        try {
            String encoded = URLEncoder.encode(tagName, StandardCharsets.UTF_8);
            String url = buildBaseUrl(cfg) + "/tags?search=" + encoded;

            HttpEntity<Void> entity = new HttpEntity<>(createAuthHeaders(cfg));
            ResponseEntity<WpCategoryTagResponse[]> resp = restTemplate.exchange(
                url, HttpMethod.GET, entity, WpCategoryTagResponse[].class
            );

            int statusCode = resp.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300 && resp.getBody() != null) {
                for (WpCategoryTagResponse t : resp.getBody()) {
                    if (t.getName().equalsIgnoreCase(tagName)) {
                        return t.getId();
                    }
                }
                return null;
            } else if (statusCode >= 400 && statusCode < 500) {
                throw new NonRetryableException("4xx findTag: " + resp);
            } else if (statusCode >= 500) {
                throw new HttpServerErrorException(resp.getStatusCode());
            }
        } catch (HttpClientErrorException e) {
            throw new NonRetryableException(e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            throw e;
        } catch (Exception e) {
            throw new NetworkException("Network error finding tag", e);
        }
        return null;
    }

    // 3) FIND / UPLOAD Media

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long findMediaIdByName(String mediaName, Website website) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return null;

        try {
            String encoded = URLEncoder.encode(mediaName, StandardCharsets.UTF_8);
            String url = buildBaseUrl(cfg) + "/media?search=" + encoded;

            HttpEntity<Void> entity = new HttpEntity<>(createAuthHeaders(cfg));
            ResponseEntity<WpMediaResponse[]> resp = restTemplate.exchange(
                url, HttpMethod.GET, entity, WpMediaResponse[].class
            );

            int statusCode = resp.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300 && resp.getBody() != null) {
                WpMediaResponse[] arr = resp.getBody();
                if (arr.length > 0) {
                    return arr[0].getId();
                }
            } else if (statusCode >= 400 && statusCode < 500) {
                throw new NonRetryableException("4xx findMedia: " + resp);
            } else if (statusCode >= 500) {
                throw new HttpServerErrorException(resp.getStatusCode());
            }
        } catch (HttpClientErrorException e) {
            throw new NonRetryableException(e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            throw e;
        } catch (Exception e) {
            throw new NetworkException("Network error finding media", e);
        }
        return null;
    }

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long uploadMedia(byte[] imageBytes, String fileName, Website website) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return null;

        String url = buildBaseUrl(cfg) + "/media";
        try {
            HttpHeaders headers = createAuthHeaders(cfg);
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            org.springframework.util.MultiValueMap<String, Object> formData = new org.springframework.util.LinkedMultiValueMap<>();
            formData.add("file", new org.springframework.core.io.ByteArrayResource(imageBytes) {
                @Override
                public String getFilename() { return fileName; }
            });

            HttpEntity<org.springframework.util.MultiValueMap<String, Object>> entity = 
                new HttpEntity<>(formData, headers);

            ResponseEntity<WpMediaResponse> resp = restTemplate.exchange(
                url, HttpMethod.POST, entity, WpMediaResponse.class
            );

            int statusCode = resp.getStatusCodeValue();
            if (statusCode >= 200 && statusCode < 300 && resp.getBody() != null) {
                return resp.getBody().getId();
            } else if (statusCode >= 400 && statusCode < 500) {
                throw new NonRetryableException("4xx uploadMedia: " + resp);
            } else if (statusCode >= 500) {
                throw new HttpServerErrorException(resp.getStatusCode());
            }
        } catch (HttpClientErrorException e) {
            throw new NonRetryableException(e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            throw e;
        } catch (Exception e) {
            throw new NetworkException("Network error uploading media", e);
        }
        return null;
    }

    // 4) CREATE / UPDATE POST

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long createPost(ArticleHeader header, Article article, Long catId, Website website,
                           LocalDateTime publishDateTime, boolean forcePublish) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return null;

        String url = buildBaseUrl(cfg) + "/posts";
        try {
            WpPostRequest req = new WpPostRequest();
            req.setTitle(article.getTitle());

            req.setContent(ArticleHelper.combineIntroOutro(article.getIntro(), article.getBody(), article.getOutro()));

            req.setSlug(header.getSlug());

            req.setCategories(Arrays.asList(catId));
            req.setDate(publishDateTime.format(WP_DATE_FORMAT));
            req.setStatus(forcePublish ? "publish" : "future");
            // Possibly set categories, tags, author here:
            // req.setCategories(Arrays.asList(12L, 34L));
            // req.setTags(Arrays.asList(56L));
            // req.setAuthor(99L);

            HttpHeaders headers = createAuthHeaders(cfg);
            headers.setContentType(MediaType.APPLICATION_JSON);
            String jsonBody = objectMapper.writeValueAsString(req);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<WpPostResponse> resp = restTemplate.exchange(
                url, HttpMethod.POST, entity, WpPostResponse.class
            );

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return resp.getBody().getId();
            } else if (resp.getStatusCode().is4xxClientError()) {
                throw new NonRetryableException("4xx createPost: " + resp);
            } else if (resp.getStatusCode().is5xxServerError()) {
                throw new HttpServerErrorException(resp.getStatusCode());
            }
        } catch (HttpClientErrorException e) {
            // 4xx
            throw new NonRetryableException(e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            // 5xx
            throw e;
        } catch (Exception e) {
            throw new NetworkException("Network error createPost", e);
        }
        return null;
    }

    @Override
    @Retryable(include = {HttpServerErrorException.class, NetworkException.class},
               maxAttempts = 3)
    public Long updatePost(Long wpPostId, ArticleHeader header, Article article, Long catId, Website website,
                           LocalDateTime publishDateTime, boolean forcePublish) {
        Website cfg = lookupSiteConfig(website);
        if (cfg == null) return wpPostId;

        String url = buildBaseUrl(cfg) + "/posts/" + wpPostId;
        try {
            WpPostRequest req = new WpPostRequest();
            req.setTitle(article.getTitle());

            req.setContent(ArticleHelper.combineIntroOutro(article.getIntro(), article.getBody(), article.getOutro()));

            req.setDate(publishDateTime.format(WP_DATE_FORMAT));
            req.setStatus(forcePublish ? "publish" : "future");

            req.setCategories(Arrays.asList(catId));

            HttpHeaders headers = createAuthHeaders(cfg);
            headers.setContentType(MediaType.APPLICATION_JSON);

            String jsonBody = objectMapper.writeValueAsString(req);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<WpPostResponse> resp = restTemplate.exchange(
                url, HttpMethod.POST, entity, WpPostResponse.class
            );

            if (resp.getStatusCode().is2xxSuccessful() && resp.getBody() != null) {
                return resp.getBody().getId();
            } else if (resp.getStatusCode().is4xxClientError()) {
                throw new NonRetryableException("4xx updatePost: " + resp);
            } else if (resp.getStatusCode().is5xxServerError()) {
                throw new HttpServerErrorException(resp.getStatusCode());
            }
        } catch (HttpClientErrorException e) {
            throw new NonRetryableException(e.getMessage(), e);
        } catch (HttpServerErrorException e) {
            throw e;
        } catch (Exception e) {
            throw new NetworkException("Network error updatePost", e);
        }
        return wpPostId;
    }

    // 5) @Recover methods

    /**
     * This method is invoked after MAX retries fail 
     * for those exceptions we declared in 'include'.
     */
    @Recover
    public Long recoverFromServerError(HttpServerErrorException ex, Object... args) {
        log.error("Reached max retries for server error: {}", ex.getMessage());
        return null; // or throw a custom exception to bubble up
    }

    @Recover
    public Long recoverFromNetworkError(NetworkException ex, Object... args) {
        log.error("Reached max retries for network error: {}", ex.getMessage());
        return null;
    }

    // 6) Helper Methods

    private Website lookupSiteConfig(Website website) {
        Website cfg = Website.getByWebsiteName(website.getWebsiteName());
        if (cfg == null) {
            log.error("No WP config found for website: {}", website.getWebsiteName());
        }
        return cfg;
    }

    private String buildBaseUrl(Website cfg) {
        return cfg.getDomain() + "/wp-json/wp/v2";
    }

    private HttpHeaders createAuthHeaders(Website cfg) {
        HttpHeaders headers = new HttpHeaders();
        String creds = cfg.getUsername() + ":" + cfg.getPassword();
        String base64Creds = java.util.Base64.getEncoder().encodeToString(creds.getBytes(StandardCharsets.UTF_8));
        headers.set("Authorization", "Basic " + base64Creds);
        return headers;
    }
}
