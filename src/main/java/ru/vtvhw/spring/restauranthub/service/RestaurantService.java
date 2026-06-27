package ru.vtvhw.spring.restauranthub.service;

import ru.vtvhw.spring.restauranthub.dto.CreateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;
import ru.vtvhw.spring.restauranthub.dto.UpdateRestaurantRequest;

import java.util.List;
import java.util.UUID;

public interface RestaurantService {
    List<RestaurantDto> getAllRestaurants();
    RestaurantDto getRestaurantById(UUID id);
    RestaurantDto createRestaurant(CreateRestaurantRequest request);
    RestaurantDto updateRestaurant(UUID id, UpdateRestaurantRequest request);
    void deleteRestaurant(UUID id);
    List<RestaurantDto> getRestaurantsByCitySortedByRating(UUID cityId);
}
