package org.example.backend.controller;

import lombok.AllArgsConstructor;
import org.example.backend.model.Station;
import org.example.backend.model.StationsList;
import org.example.backend.service.SearchStationsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stations")
@AllArgsConstructor
public class SearchStationsController {

    final SearchStationsService searchStationsService;

    @GetMapping
    public List<Station> getStationsAround(@RequestParam Double latitude, @RequestParam Double longitude){
        return searchStationsService.getStationsAround(latitude, longitude);
    }

}
