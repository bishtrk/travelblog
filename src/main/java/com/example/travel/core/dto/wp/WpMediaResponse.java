package com.example.travel.core.dto.wp;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class WpMediaResponse {
    private Long id;
    private String date;
    private Guid guid;
    private String source_url;

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    public static class Guid {
        private String rendered;
    }
}

