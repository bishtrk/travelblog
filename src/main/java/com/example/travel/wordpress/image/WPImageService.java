package com.example.travel.wordpress.image;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

@Service
public class WPImageService {

    public byte[] downloadAndResizeImage(String imageUrl) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream in = new URL(imageUrl).openStream()) {
/*            Thumbnails.of(in)
                .scale(0.7f)
                .outputFormat("jpg")
                .toOutputStream(baos);*/
        } catch (IOException e) {
        //    logger.error("Error downloading and resizing image: ", e);
            return null;
        }
        return baos.toByteArray();
    }
}