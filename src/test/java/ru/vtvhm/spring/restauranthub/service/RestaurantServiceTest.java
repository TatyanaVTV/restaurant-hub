package ru.vtvhm.spring.restauranthub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vtvhw.spring.restauranthub.dto.CreateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;
import ru.vtvhw.spring.restauranthub.dto.UpdateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.entity.City;
import ru.vtvhw.spring.restauranthub.entity.Restaurant;
import ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException;
import ru.vtvhw.spring.restauranthub.mapper.RestaurantMapper;
import ru.vtvhw.spring.restauranthub.repository.jdbc.RestaurantJdbcRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.CityRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.RestaurantRepository;
import ru.vtvhw.spring.restauranthub.service.impl.RestaurantServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RestaurantServiceTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private RestaurantJdbcRepository jdbcRepository;

    @Mock
    private RestaurantMapper restaurantMapper;

    @InjectMocks
    private RestaurantServiceImpl restaurantService;

    private static final String TEST_NAME = "Test";
    private static final String NEW_STR = "New";
    private static final String OLD_STR = "Old";
    private static final City MSK = City.builder().id(UUID.randomUUID()).name("Moscow").build();
    private static final City KAZAN = City.builder().id(UUID.randomUUID()).name("Kazan").build();

    @Test
    void getAllRestaurants_shouldReturnListOfDtos() {
        var restaurant = Restaurant.builder()
                .id(UUID.randomUUID())
                .name(TEST_NAME)
                .city(MSK)
                .build();

        var dto = RestaurantDto.builder()
                .id(restaurant.getId())
                .name(restaurant.getName())
                .build();

        when(restaurantRepository.findAll()).thenReturn(List.of(restaurant));
        when(restaurantMapper.toDto(restaurant)).thenReturn(dto);

        var result = restaurantService.getAllRestaurants();

        assertThat(result).hasSize(1).containsExactly(dto);
    }

    @Test
    void getRestaurantById_shouldReturnDto_whenExists() {
        var id = UUID.randomUUID();

        var restaurant = Restaurant.builder()
                .id(id)
                .name(TEST_NAME)
                .city(MSK)
                .build();

        var dto = RestaurantDto.builder().id(id).name(TEST_NAME).build();

        when(restaurantRepository.findById(id)).thenReturn(Optional.of(restaurant));
        when(restaurantMapper.toDto(restaurant)).thenReturn(dto);

        var result = restaurantService.getRestaurantById(id);

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getRestaurantById_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        when(restaurantRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.getRestaurantById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Ресторан с ID = %s не найден", id));
    }

    @Test
    void createRestaurant_shouldSaveAndReturnDto() {
        var request = new CreateRestaurantRequest();
        request.setName(TEST_NAME);
        request.setCityId(MSK.getId());

        var restaurant = Restaurant.builder()
                .id(UUID.randomUUID())
                .city(MSK)
                .name(TEST_NAME)
                .build();

        var dto = RestaurantDto.builder().id(restaurant.getId()).name(TEST_NAME).build();

        when(cityRepository.findById(MSK.getId())).thenReturn(Optional.of(MSK));
        when(restaurantRepository.save(any(Restaurant.class))).thenReturn(restaurant);
        when(restaurantMapper.toDto(restaurant)).thenReturn(dto);

        var result = restaurantService.createRestaurant(request);

        assertThat(result).isEqualTo(dto);
        verify(restaurantRepository).save(any(Restaurant.class));
    }

    @Test
    void createRestaurant_shouldThrowNotFound_whenCityMissing() {
        var cityId = UUID.randomUUID();
        var request = new CreateRestaurantRequest();
        request.setName(TEST_NAME);
        request.setCityId(cityId);

        when(cityRepository.findById(cityId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.createRestaurant(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Город с ID = %s не найден", cityId));
    }

    @Test
    void updateRestaurant_shouldUpdateAndReturnDto_whenExists() {
        var id = UUID.randomUUID();

        var existing = Restaurant.builder()
                .id(id)
                .name(OLD_STR)
                .city(MSK)
                .build();

        var request = new UpdateRestaurantRequest();
        request.setName(NEW_STR);
        request.setCityId(KAZAN.getId());

        var updated = Restaurant.builder()
                .id(id)
                .name(NEW_STR)
                .city(KAZAN)
                .build();

        var dto = RestaurantDto.builder().id(id).name(NEW_STR).build();

        when(restaurantRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cityRepository.findById(KAZAN.getId())).thenReturn(Optional.of(KAZAN));
        when(restaurantRepository.save(existing)).thenReturn(updated);
        when(restaurantMapper.toDto(updated)).thenReturn(dto);

        var result = restaurantService.updateRestaurant(id, request);

        assertThat(result).isEqualTo(dto);
        assertThat(existing.getName()).isEqualTo(NEW_STR);
        assertThat(existing.getCity()).isEqualTo(KAZAN);
        verify(restaurantRepository).save(existing);
    }

    @Test
    void updateRestaurant_shouldUpdateOnlyName_whenCityIdIsNull() {
        var id = UUID.randomUUID();

        var existing = Restaurant.builder().id(id).name(OLD_STR).city(MSK).build();

        var request = new UpdateRestaurantRequest();
        request.setName(NEW_STR);
        request.setCityId(null);

        var updated = Restaurant.builder().id(id).name(NEW_STR).city(MSK).build();
        var dto = RestaurantDto.builder().id(id).name(NEW_STR).build();

        when(restaurantRepository.findById(id)).thenReturn(Optional.of(existing));
        when(restaurantRepository.save(existing)).thenReturn(updated);
        when(restaurantMapper.toDto(updated)).thenReturn(dto);

        var result = restaurantService.updateRestaurant(id, request);

        assertThat(result).isEqualTo(dto);
        assertThat(existing.getName()).isEqualTo("New");
        verify(cityRepository, never()).findById(any());
        verify(restaurantRepository).save(existing);
    }

    @Test
    void updateRestaurant_shouldThrowNotFound_whenRestaurantMissing() {
        var id = UUID.randomUUID();
        var request = new UpdateRestaurantRequest();
        request.setName(NEW_STR);

        when(restaurantRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.updateRestaurant(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Ресторан с ID = %s не найден", id));
    }

    @Test
    void updateRestaurant_shouldThrowNotFound_whenNewCityMissing() {
        var id = UUID.randomUUID();

        var existing = new Restaurant(OLD_STR, MSK);
        existing.setId(id);

        var request = new UpdateRestaurantRequest();
        request.setName(NEW_STR);
        request.setCityId(KAZAN.getId());

        when(restaurantRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cityRepository.findById(KAZAN.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.updateRestaurant(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Город с ID = %s не найден", KAZAN.getId()));
    }

    @Test
    void deleteRestaurant_shouldDelete_whenExists() {
        var id = UUID.randomUUID();
        when(restaurantRepository.existsById(id)).thenReturn(true);

        restaurantService.deleteRestaurant(id);

        verify(restaurantRepository).deleteById(id);
    }

    @Test
    void deleteRestaurant_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        when(restaurantRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> restaurantService.deleteRestaurant(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Ресторан с ID = %s не найден", id));
    }

    @Test
    void getRestaurantsByCitySorted_shouldCallJdbcAndReturnDtos() {
        var cityId = UUID.randomUUID();

        var dto = RestaurantDto.builder().id(UUID.randomUUID()).name(TEST_NAME).build();
        var expected = List.of(dto);

        when(jdbcRepository.findRestaurantsByCityOrderByRatingDesc(cityId)).thenReturn(expected);

        var result = restaurantService.getRestaurantsByCitySortedByRating(cityId);

        assertThat(result).isEqualTo(expected);
        verify(jdbcRepository).findRestaurantsByCityOrderByRatingDesc(cityId);
    }
}
