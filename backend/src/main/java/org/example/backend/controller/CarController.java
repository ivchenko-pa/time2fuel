package org.example.backend.controller;

import lombok.AllArgsConstructor;
import org.example.backend.model.Car;
import org.example.backend.model.MobileDeEntity;
import org.example.backend.model.TechSpec;
import org.example.backend.model.TechSpecsResponse;
import org.example.backend.service.CarService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/car")
@AllArgsConstructor
public class CarController {

    private final CarService carService;

    @GetMapping("/brands")
    public List<MobileDeEntity> getBrands(){
        return carService.getMobileDeEntities("");
    }

    @GetMapping("/models")
    public List<MobileDeEntity> getModels(@RequestParam String q){
        return carService.getMobileDeEntities(q);
    }

    @PostMapping("/techSpecs")
    public List<TechSpec> getTechSpecs(@RequestBody Car car){
        return carService.getTechSpecs(car);
    }
}
