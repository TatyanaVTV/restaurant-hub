package ru.vtvhw.spring.restauranthub.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.vtvhw.spring.restauranthub.dto.CityDto;
import ru.vtvhw.spring.restauranthub.dto.CreateCityRequest;
import ru.vtvhw.spring.restauranthub.entity.City;
import ru.vtvhw.spring.restauranthub.mapper.CityMapper;
import ru.vtvhw.spring.restauranthub.repository.jpa.CityRepository;
import ru.vtvhw.spring.restauranthub.service.CityService;

import java.util.List;
import java.util.UUID;

import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.cityNotFound;

@Service
@Transactional
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {

    private final CityRepository cityRepository;
    private final CityMapper mapper;

    @Override
    public List<CityDto> getAllCities() {
        return cityRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    public CityDto getCityById(UUID id) {
        var city = cityRepository.findById(id)
                .orElseThrow(() -> cityNotFound(id));
        return mapper.toDto(city);
    }

    @Override
    public CityDto createCity(CreateCityRequest request) {
        var city = new City(request.getName());
        var saved = cityRepository.save(city);
        return mapper.toDto(saved);
    }

    @Override
    public CityDto updateCity(UUID id, CreateCityRequest request) {
        var city = cityRepository.findById(id)
                .orElseThrow(() -> cityNotFound(id));
        city.setName(request.getName());
        var updated = cityRepository.save(city);
        return mapper.toDto(updated);
    }

    @Override
    public void deleteCity(UUID id) {
        if (!cityRepository.existsById(id)) {
            throw cityNotFound(id);
        }
        cityRepository.deleteById(id);
    }
}
