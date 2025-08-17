package com.example.travel.directions;

import com.example.travel.core.attraction.DestinationDAO;
import com.example.travel.directions.model.DetailedDirections;
import com.example.travel.directions.model.DirectionSummary;
import com.example.travel.directions.model.Directions;
import com.example.travel.directions.repository.DetailedDirectionsRepository;
import com.example.travel.directions.repository.DirectionSummaryRepository;
import com.example.travel.directions.repository.DirectionsRepository;
import com.example.travel.model.Destination;
import com.example.travel.repository.DestinationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/directions")
public class DirectionsController {

    @Autowired
    private DetailedDirectionsRepository detailedDirectionsRepo;

    @Autowired
    private DestinationRepository destinationRepo;

    @Autowired
    private DirectionSummaryRepository summaryRepo;

    @Autowired
    DestinationDAO destinationDAO;

    @PostMapping
    public DirectionSummary createDirectionSummary(
            @RequestParam String originContinent,
            @RequestParam String originCountry,
            @RequestParam String originCity,
            @RequestParam String originPoint,
            @RequestParam String destPoint,
            @RequestBody DetailedDirections detailedDirections
    ) {
        // 1) Store the raw/detailed directions doc (optional if you need it).
        DetailedDirections savedDetailed = detailedDirectionsRepo.save(detailedDirections);

        // 2) Create or get the 'Destination' docs
        //    We'll mark them as ORIGIN / DESTINATION
        Destination origin = new Destination();
        Destination originCityDest = destinationDAO.findOrCreateDestination(
                originCity, originCountry, originContinent, false
        );

        //originContinent, originCountry, originCity, DestinationEnd.ORIGIN
        origin = destinationRepo.save(origin);
        //TODO set more properties

//        Destination dest = new Destination();
        //destinationContinent, destinationCountry, destinationCity, DestinationEnd.DESTINATION
//        dest = destinationRepo.save(dest);
        //TODO set more properties

        // 3) Transform DetailedDirections -> DirectionSummary
        DirectionSummary summary = DirectionsTransformer.buildSummary
                (detailedDirections, originCityDest, originPoint, destPoint);

        // 2) Check if a matching doc already exists in MongoDB
        DirectionSummary existing = summaryRepo.findByOriginNameAndDestinationName(
                summary.getOriginName(),
                summary.getDestinationName()
        );

        // 3) If it exists, update fields, else insert
        if (existing != null) {
            // Update the existing doc's relevant fields from the newly built summary
            existing.setOriginRef(summary.getOriginRef());
            existing.setOrigin(summary.getOrigin());
            existing.setDestination(summary.getDestination());
            existing.setOriginName(summary.getOriginName());
            existing.setDestinationName(summary.getDestinationName());
            existing.setLegs(summary.getLegs());

            // Now save the updated existing doc
            summary = summaryRepo.save(existing);
        } else {
            // Insert a new doc
            summary = summaryRepo.save(summary);
        }

        // 4) Save summary
        summary = summaryRepo.save(summary);

        return summary;
    }

    @Autowired
    private DirectionsRepository directionsRepository;

    @PostMapping("/directions")
    public Directions createDirections(@RequestBody Directions directions) {
        // Save the entire directions JSON as one MongoDB document.
        return directionsRepository.save(directions);
    }

    @GetMapping("/directions/{id}")
    public Directions getDirections(@PathVariable String id) {
        return directionsRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Directions not found: " + id));
    }

    @GetMapping("/directions")
    public List<Directions> getAllDirections() {
        return directionsRepository.findAll();
    }

    @DeleteMapping("/directions/{id}")
    public void deleteDirections(@PathVariable String id) {
        directionsRepository.deleteById(id);
    }

}

