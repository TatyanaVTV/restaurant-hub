package ru.vtvhw.spring.restauranthub.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.vtvhw.spring.restauranthub.dto.CityDto;
import ru.vtvhw.spring.restauranthub.dto.CreateCityRequest;
import ru.vtvhw.spring.restauranthub.service.CityService;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@RestController
@RequestMapping("/api/v1/cities")
@RequiredArgsConstructor
public class CityController {
    private final CityService cityService;

    @GetMapping
    public List<CityDto> getAllCities() {
        return cityService.getAllCities();
    }

    @GetMapping("/{id}")
    public CityDto getCityById(@PathVariable UUID id) {
        return cityService.getCityById(id);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public CityDto createCity(@Valid @RequestBody CreateCityRequest request) {
        return cityService.createCity(request);
    }

    @PutMapping("/{id}")
    public CityDto updateCity(@PathVariable UUID id, @Valid @RequestBody CreateCityRequest request) {
        return cityService.updateCity(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void deleteCity(@PathVariable UUID id) {
        cityService.deleteCity(id);
    }
}
