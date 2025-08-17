package com.example.travel.core.attraction;

import com.example.travel.model.Destination;
import com.example.travel.model.enums.DestinationType;
import com.example.travel.repository.DestinationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class DestinationDAO {

    private final DestinationRepository destinationRepository;

    public Destination updateCity(Destination d, String cityName, String country, String continent) {
        // partial update

        d.setName(cityName);
        d.setParentUbId(country);
        d.setDestinationType(DestinationType.CITY);
        d.setUpdatedAt(LocalDateTime.now());

        Optional<Destination> parent = destinationRepository.findByUbId(country);
        if (parent.isEmpty()) {
            parent = insertCountry(country, continent);
        }
        d.setParentId(parent.get().getId());

        return destinationRepository.save(d);
    }

    private DestinationHelper destinationHelper;

    public Destination findOrCreateDestination( String cityName,
                                                String country,
                                                String continent,
                                                boolean forceUpdate) {

        String ubId = destinationHelper.buildDestinationUbId(country, cityName);

        Optional<Destination> existing = destinationRepository.findByUbId(ubId);
        if (existing.isPresent()) {
            return updateCity(existing.get(), cityName, country, continent);
        }
        else {
            return insertCity(ubId, cityName, country, continent);
        }
    }

    public Destination insertCity(String ubId, String cityName, String country, String continent) {

        Destination city = new Destination();
        city.setParentUbId(country);
        city.setName(cityName);
        city.setUbId(ubId);
        city.setCreatedAt(LocalDateTime.now());
        city.setUpdatedAt(LocalDateTime.now());
        city.setDestinationType(DestinationType.CITY);

        Optional<Destination> parent = destinationRepository.findByUbId(country);
        if (parent.isEmpty()) {
            parent = insertCountry(country, continent);
        }
        city.setParentId(parent.get().getId());

        return destinationRepository.save(city);
    }

    public Optional<Destination>  insertCountry(String countryName, String continent) {
        Destination country = new Destination();
        country.setParentUbId(continent);

        Optional<Destination> continentDestOpt = destinationRepository.findByUbId(continent);
        if (continentDestOpt.isEmpty())
            continentDestOpt= insertContinent(continent);

        country.setParentId(continentDestOpt.get().getId());

        country.setName(countryName);
        country.setUbId(countryName);
        country.setCreatedAt(LocalDateTime.now());
        country.setUpdatedAt(LocalDateTime.now());

        country.setDestinationType(DestinationType.COUNTRY);
        destinationRepository.save(country);

        return Optional.of(country);
    }

    public Optional<Destination> insertContinent(String continent) {
        Destination parentNew = new Destination();
        parentNew.setParentUbId("ROOT");
        parentNew.setName(continent);
        parentNew.setUbId(continent);
        parentNew.setCreatedAt(LocalDateTime.now());
        parentNew.setUpdatedAt(LocalDateTime.now());
        parentNew.setDestinationType(DestinationType.CONTINENT);
        destinationRepository.save(parentNew);
        return Optional.of(parentNew);
    }

}
