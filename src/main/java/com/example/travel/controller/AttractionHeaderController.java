package com.example.travel.controller;

import com.example.travel.model.AttractionHeader;
import com.example.travel.services.AttractionHeaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attraction-headers")
public class AttractionHeaderController {

/*    @Autowired
    private AttractionHeaderService attractionHeaderService;

    @GetMapping
    public List<AttractionHeader> getAll() {
        return attractionHeaderService.findAll();
    }

    @GetMapping("/{id}")
    public AttractionHeader getById(@PathVariable String id) {
        return attractionHeaderService.findById(id)
                .orElseThrow(() -> new RuntimeException("AttractionHeader not found: " + id));
    }

    @PostMapping
    public AttractionHeader create(@RequestBody AttractionHeader header) {
        return attractionHeaderService.create(header);
    }

    @PutMapping("/{id}")
    public AttractionHeader update(@PathVariable String id, @RequestBody AttractionHeader updated) {
        return attractionHeaderService.update(id, updated);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        attractionHeaderService.delete(id);
    }*/
}

