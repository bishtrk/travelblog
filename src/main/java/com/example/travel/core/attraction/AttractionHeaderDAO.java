package com.example.travel.core.attraction;

import com.example.travel.model.AttractionHeader;
import com.example.travel.model.Destination;
import com.example.travel.repository.AttractionHeaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AttractionHeaderDAO {

    private final AttractionHeaderRepository attractionHeaderRepository;

    public AttractionHeader findOrCreateAttractionHeader(String ubId,
                                                          String title,
                                                          Destination destination,
                                                          boolean forceUpdate) {
        Optional<AttractionHeader> existing = attractionHeaderRepository.findByUbId(ubId);
        AttractionHeader h = new AttractionHeader();
        if (existing.isEmpty()) {
            h.setUbId(ubId);
            h.setCreatedAt(LocalDateTime.now());
        }
        else
            h = existing.get();

        h.setName(title);
        h.setDestinationUbId(destination.getUbId());
        h.setDestinationId(destination.getId());
        h.setUpdatedAt(LocalDateTime.now());
        return attractionHeaderRepository.save(h);

    }

}
