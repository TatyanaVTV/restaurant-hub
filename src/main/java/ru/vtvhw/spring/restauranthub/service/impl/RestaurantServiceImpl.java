package ru.vtvhw.spring.restauranthub.service.impl;

import lombok.RequiredArgsConstructor;
import ru.vtvhw.spring.restauranthub.dto.CreateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;
import ru.vtvhw.spring.restauranthub.dto.UpdateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.entity.Restaurant;
import ru.vtvhw.spring.restauranthub.mapper.RestaurantMapper;
import ru.vtvhw.spring.restauranthub.repository.jdbc.RestaurantJdbcRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.CityRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.RestaurantRepository;
import ru.vtvhw.spring.restauranthub.service.RestaurantService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

import static java.util.Objects.nonNull;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.cityNotFound;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.restaurantNotFound;

@Service
@Transactional
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {
    private final RestaurantRepository restaurantRepository;
    private final CityRepository cityRepository;
    private final RestaurantJdbcRepository jdbcRepository;
    private final RestaurantMapper mapper;

    @Override
    public List<RestaurantDto> getAllRestaurants() {
        return restaurantRepository.findAll().stream().map(mapper::toDto).toList();
    }

    @Override
    public RestaurantDto getRestaurantById(UUID id) {
        var restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> restaurantNotFound(id));
        return mapper.toDto(restaurant);
    }

    @Override
    public RestaurantDto createRestaurant(CreateRestaurantRequest request) {
        var city = cityRepository.findById(request.getCityId())
                .orElseThrow(() -> cityNotFound(request.getCityId()));
        var restaurant = new Restaurant(request.getName(), city);
        var saved = restaurantRepository.save(restaurant);
        return mapper.toDto(saved);
    }

    @Override
    public RestaurantDto updateRestaurant(UUID id, UpdateRestaurantRequest request) {
        var restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> restaurantNotFound(id));
        restaurant.setName(request.getName());
        if (nonNull(request.getCityId())) {
            var city = cityRepository.findById(request.getCityId())
                    .orElseThrow(() -> cityNotFound(request.getCityId()));
            restaurant.setCity(city);
        }
        var updated = restaurantRepository.save(restaurant);
        return mapper.toDto(updated);
    }

    @Override
    public void deleteRestaurant(UUID id) {
        if (!restaurantRepository.existsById(id)) {
            throw restaurantNotFound(id);
        }
        restaurantRepository.deleteById(id);
    }

    @Override
    public List<RestaurantDto> getRestaurantsByCitySortedByRating(UUID cityId) {
        return jdbcRepository.findRestaurantsByCityOrderByRatingDesc(cityId);
    }
}
