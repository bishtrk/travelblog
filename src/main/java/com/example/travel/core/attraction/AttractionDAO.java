package com.example.travel.core.attraction;

import com.example.travel.model.Attraction;
import com.example.travel.model.AttractionHeader;
import com.example.travel.repository.AttractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AttractionDAO {

    private final AttractionRepository attractionRepository;

    public void findOrCreateAttraction(String ubId,
                                       AttractionHeader attractionHeader,
                                       Attraction attr,
                                       String language,
                                       boolean forceUpdate) {
        Optional<Attraction> existing = attractionRepository.findByUbId(ubId);
        Attraction a = new Attraction();
        if (existing.isEmpty()) {
            a.setCreatedAt(LocalDateTime.now());
            a.setUbId(ubId);
            a.setLanguageCode(language);
        }
        else
            a = existing.get();
            // partial update
        a.setAttractionHeaderUbId(attractionHeader.getUbId());
        a.setAttractionHeaderId(attractionHeader.getId());
        a.setTitle(attr.getTitle());
        a.setWhatIsIt(attr.getWhatIsIt());
        a.setWhatToSeeOrDo(attr.getWhatToSeeOrDo());
        a.setDontMiss(attr.getDontMiss());
        a.setInsiderTravelTips(attr.getInsiderTravelTips());
        a.setUpdatedAt(LocalDateTime.now());
        attractionRepository.save(a);

    }
}
