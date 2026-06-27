package ru.vtvhw.spring.restauranthub.service;

import ru.vtvhw.spring.restauranthub.dto.CityDto;
import ru.vtvhw.spring.restauranthub.dto.CreateCityRequest;

import java.util.List;
import java.util.UUID;

public interface CityService {
    List<CityDto> getAllCities();
    CityDto getCityById(UUID id);
    CityDto createCity(CreateCityRequest request);
    CityDto updateCity(UUID id, CreateCityRequest request);
    void deleteCity(UUID id);
}
