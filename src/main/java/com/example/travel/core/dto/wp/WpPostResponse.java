package com.example.travel.core.dto.wp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;



@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class WpPostResponse {
    private Long id;
    private String date;
    private String slug;
    private String status;
    private String link;
}
