package com.example.travel.directions;

import com.example.travel.directions.model.DirectionSummary;
import com.example.travel.directions.repository.DirectionSummaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/directions-summary")
public class DirectionsSummaryController {

    @Autowired
    private DirectionSummaryRepository summaryRepository;

    @PostMapping
    public DirectionSummary createSummary(@RequestBody DirectionSummary summary) {
        // We assume you have built the summary from the full JSON + request params
        // before calling this endpoint. Or do the transformation inside a service layer.

        return summaryRepository.save(summary);
    }

    @GetMapping("/{id}")
    public DirectionSummary getSummary(@PathVariable String id) {
        return summaryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Summary not found: " + id));
    }

    @GetMapping
    public List<DirectionSummary> getAllSummaries() {
        return summaryRepository.findAll();
    }
}

