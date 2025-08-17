package com.example.travel.anyblog;

import com.example.travel.model.Container;
import com.example.travel.model.enums.ContainerType;
import com.example.travel.repository.ContainerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ContainerDAO {

    private final ContainerRepository containerRepository;

    public Container updateCity(Container d, String cityName, String country, String continent) {
        // partial update

        d.setName(cityName);
        d.setParentUbId(country);
        d.setContainerType(ContainerType.CITY);
        d.setUpdatedAt(LocalDateTime.now());

        Optional<Container> parent = containerRepository.findByUbId(country);
        if (parent.isEmpty()) {
            parent = insertCountry(country, continent);
        }
        d.setParentId(parent.get().getId());

        return containerRepository.save(d);
    }

    public Container insertCity(String ubId, String cityName, String country, String continent) {

        Container city = new Container();
        city.setParentUbId(country);
        city.setName(cityName);
        city.setUbId(ubId);
        city.setCreatedAt(LocalDateTime.now());
        city.setUpdatedAt(LocalDateTime.now());
        city.setContainerType(ContainerType.CITY);

        Optional<Container> parent = containerRepository.findByUbId(country);
        if (parent.isEmpty()) {
            parent = insertCountry(country, continent);
        }
        city.setParentId(parent.get().getId());

        return containerRepository.save(city);
    }

    public Optional<Container>  insertCountry(String countryName, String continent) {
        Container country = new Container();
        country.setParentUbId(continent);

        Optional<Container> continentDestOpt = containerRepository.findByUbId(continent);
        if (continentDestOpt.isEmpty())
            continentDestOpt= insertContinent(continent);

        country.setParentId(continentDestOpt.get().getId());

        country.setName(countryName);
        country.setUbId(countryName);
        country.setCreatedAt(LocalDateTime.now());
        country.setUpdatedAt(LocalDateTime.now());

        country.setContainerType(ContainerType.COUNTRY);
        containerRepository.save(country);

        return Optional.of(country);
    }

    public Optional<Container> insertContinent(String continent) {
        Container parentNew = new Container();
        parentNew.setParentUbId("ROOT");
        parentNew.setName(continent);
        parentNew.setUbId(continent);
        parentNew.setCreatedAt(LocalDateTime.now());
        parentNew.setUpdatedAt(LocalDateTime.now());
        parentNew.setContainerType(ContainerType.CONTINENT);
        containerRepository.save(parentNew);
        return Optional.of(parentNew);
    }

}
