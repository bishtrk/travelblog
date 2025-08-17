package com.example.travel.wordpress;

import com.example.travel.wordpress.dto.CategoryInfo;
import com.example.travel.wordpress.dto.PostInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.Base64;

@Service
public class WordpressGetPosts {

    @Autowired
    private RestTemplate restTemplate;

    public List<PostInfo> findPostsInCategoryByName(String categoryName, String wordpressSite, String username, String password) {
        Long categoryId = getCategoryIdByName(categoryName, wordpressSite, username, password);
        if (categoryId != null) {
            return getPostsForCategory(categoryId, wordpressSite, username, password);
        } else {
            System.out.println("Category '" + categoryName + "' not found.");
            return null;
        }
    }

    public List<PostInfo> getPostsForCategory(Long categoryId, String wordpressSite, String username, String password) {
        int perPage = 100;
        String api_url = wordpressSite + "/wp-json/wp/v2/posts?categories=" + categoryId + "&page=1&per_page=" + perPage + "&_fields=id,link";
        ResponseEntity<PostInfo[]> response = makeGetRequest(username, password, api_url, PostInfo[].class);

        if (response.getStatusCode().is2xxSuccessful()) {
            PostInfo[] postsData = response.getBody();
            List<PostInfo> postsInfo = new ArrayList<>();
            for (PostInfo post : postsData) {
                postsInfo.add(post);
            }
            System.out.println("Total posts for category retrieved: " + postsInfo.size());
            return postsInfo;
        } else {
            System.out.println("Error: " + response.getStatusCode());
            return null;
        }
    }

    public List<PostInfo> getAllPosts(Long categoryId, String wordpressSite, String username, String password) {
        int perPage = 100;
        int page = 1;
        List<PostInfo> allPostsInfo = new ArrayList<>();
        String api_url = wordpressSite + "/wp-json/wp/v2/posts?categories=" + categoryId + "&page=" + page + "&per_page=" + perPage + "&_fields=id,link";
        ResponseEntity<PostInfo[]> response = makeGetRequest(username, password, api_url, PostInfo[].class);

        if (response.getStatusCode().is2xxSuccessful()) {
            PostInfo[] postsData = response.getBody();
            int totalPosts = Integer.parseInt(response.getHeaders().get("X-WP-Total").get(0));
            int totalPages = (int) Math.ceil((double) totalPosts / perPage);

            while (page <= totalPages) {
                api_url = wordpressSite + "/wp-json/wp/v2/posts?categories=" + categoryId + "&page=" + page + "&per_page=" + perPage + "&_fields=id,link";
                response = makeGetRequest(username, password, api_url, PostInfo[].class);
                postsData = response.getBody();
                for (PostInfo post : postsData) {
                    allPostsInfo.add(post);
                }
                page++;
            }
            System.out.println("Total posts retrieved: " + allPostsInfo.size());
            return allPostsInfo;
        } else {
            System.out.println("Error: Unable to retrieve posts. Status code " + response.getStatusCode());
            return null;
        }
    }

    private Long getCategoryIdByName(String categoryName, String wordpressSite, String username, String password) {
        String api_url = wordpressSite + "/wp-json/wp/v2/categories?slug=" + categoryName + "&_fields=id,name";
        ResponseEntity<CategoryInfo[]> response = makeGetRequest(username, password, api_url, CategoryInfo[].class);

        if (response.getStatusCode().is2xxSuccessful()) {
            CategoryInfo[] categories = response.getBody();
            if (categories != null && categories.length > 0) {
                return categories[0].getId();
            } else {
                return null;
            }
        } else {
            System.out.println("Error: " + response.getStatusCode());
            return null;
        }
    }

    private <T> ResponseEntity<T> makeGetRequest(String username, String password, String url, Class<T> responseType) {
        String auth = username + ":" + password;
        byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes());
        String authHeader = "Basic " + new String(encodedAuth);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", authHeader);

        HttpEntity<T> entity = new HttpEntity<>(headers);
        return restTemplate.exchange(url, HttpMethod.GET, entity, responseType);
    }
}