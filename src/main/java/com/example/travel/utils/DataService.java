package com.example.travel.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class DataService {

    @Autowired
    private OAuth2Utils oAuth2Utils;

    public String fetchData() {
        TokenResponse tokenResponse = oAuth2Utils.getAccessToken();
        String token = tokenResponse.getAccess_token();

        ResponseEntity<String> response = oAuth2Utils.httpGet(token, "https://api.example.com/data");

        if (response.getStatusCode() == HttpStatus.OK) {
            return response.getBody();
        } else {
            throw new RuntimeException("Error fetching data: " + response.getStatusCode());
        }
    }
}