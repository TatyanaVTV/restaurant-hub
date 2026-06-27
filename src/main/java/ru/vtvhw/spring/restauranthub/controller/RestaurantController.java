package ru.vtvhw.spring.restauranthub.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.vtvhw.spring.restauranthub.dto.CreateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;
import ru.vtvhw.spring.restauranthub.dto.UpdateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.service.RestaurantService;

import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.NO_CONTENT;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {
    private final RestaurantService restaurantService;

    @GetMapping
    public List<RestaurantDto> getAllRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/{id}")
    public RestaurantDto getRestaurantById(@PathVariable UUID id) {
        return restaurantService.getRestaurantById(id);
    }

    @GetMapping("/city/{cityId}")
    public List<RestaurantDto> getRestaurantsByCitySorted(@PathVariable UUID cityId) {
        return restaurantService.getRestaurantsByCitySortedByRating(cityId);
    }

    @PostMapping
    @ResponseStatus(CREATED)
    public RestaurantDto createRestaurant(@Valid @RequestBody CreateRestaurantRequest request) {
        return restaurantService.createRestaurant(request);
    }

    @PutMapping("/{id}")
    public RestaurantDto updateRestaurant(@PathVariable UUID id, @Valid @RequestBody UpdateRestaurantRequest request) {
        return restaurantService.updateRestaurant(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(NO_CONTENT)
    public void deleteRestaurant(@PathVariable UUID id) {
        restaurantService.deleteRestaurant(id);
    }
}
