package com.example.travel.wordpress.image;

import org.springframework.stereotype.Service;

@Service
public class WordPressImageServiceBkp {

/*    public ResponseEntity<String> uploadImage(String filename, String url, String token, byte[] data, String caption) {
        // Prepare headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        headers.set("Authorization", "Basic " + Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8)));

        // Prepare file part
        Resource resource = new ByteArrayResource(data) {
            @Override
            public String getFilename() {
                return filename;
            }
        };
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("file", resource);
        formData.add("caption", caption);

        // Create request entity
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(formData, headers);

        // Send POST request
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url + "/wp-json/wp/v2/media", requestEntity, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                logger.info("Image uploaded successfully with caption.");
            } else {
                logger.error("Error uploading image: {}", response.getStatusCode());
            }
            return response;
        } catch (RestClientException e) {
            logger.error("Error uploading image: ", e);
            return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }*/
}