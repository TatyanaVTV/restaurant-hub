package ru.vtvhm.spring.restauranthub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.vtvhw.spring.restauranthub.RestaurantApplication;
import ru.vtvhw.spring.restauranthub.controller.RestaurantController;
import ru.vtvhw.spring.restauranthub.dto.CreateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;
import ru.vtvhw.spring.restauranthub.dto.UpdateRestaurantRequest;
import ru.vtvhw.spring.restauranthub.service.RestaurantService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.restaurantNotFound;

@ContextConfiguration(classes = RestaurantApplication.class)
@WebMvcTest(RestaurantController.class)
public class RestaurantControllerTest {
    private static final String BASE_URL = "/api/v1/restaurants";
    private static final UUID RESTAURANT_ID = UUID.randomUUID();
    private static final UUID CITY_ID = UUID.randomUUID();
    private static final String CITY_NAME = "Moscow";
    private static final String RESTAURANT_NAME = "Tasty";
    private static final BigDecimal RATING = BigDecimal.valueOf(4.7);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private RestaurantService restaurantService;

    private RestaurantDto restaurantDto;
    private CreateRestaurantRequest createRequest;
    private UpdateRestaurantRequest updateRequest;

    @BeforeEach
    void setUp() {
        restaurantDto = RestaurantDto.builder()
                .id(RESTAURANT_ID)
                .name(RESTAURANT_NAME)
                .cityId(CITY_ID)
                .cityName(CITY_NAME)
                .averageRating(RATING)
                .build();

        createRequest = new CreateRestaurantRequest();
        createRequest.setName(RESTAURANT_NAME);
        createRequest.setCityId(CITY_ID);

        updateRequest = new UpdateRestaurantRequest();
        updateRequest.setName("New Name");
        updateRequest.setCityId(CITY_ID);
    }

    @Test
    void getAllRestaurants_shouldReturnList() throws Exception {
        when(restaurantService.getAllRestaurants()).thenReturn(List.of(restaurantDto));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(RESTAURANT_ID.toString()))
                .andExpect(jsonPath("$[0].name").value(RESTAURANT_NAME));
    }

    @Test
    void getRestaurantById_shouldReturnRestaurant_whenExists() throws Exception {
        when(restaurantService.getRestaurantById(RESTAURANT_ID)).thenReturn(restaurantDto);

        mockMvc.perform(get(BASE_URL + "/{id}", RESTAURANT_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(RESTAURANT_ID.toString()))
                .andExpect(jsonPath("$.name").value(RESTAURANT_NAME));
    }

    @Test
    void getRestaurantById_shouldReturn404_whenNotFound() throws Exception {
        when(restaurantService.getRestaurantById(RESTAURANT_ID))
                .thenThrow(restaurantNotFound(RESTAURANT_ID));

        mockMvc.perform(get(BASE_URL + "/{id}", RESTAURANT_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void getRestaurantsByCity_shouldReturnSortedList() throws Exception {
        when(restaurantService.getRestaurantsByCitySortedByRating(CITY_ID))
                .thenReturn(List.of(restaurantDto));

        mockMvc.perform(get(BASE_URL + "/city/{cityId}", CITY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].averageRating").value(RATING.doubleValue()));
    }

    @Test
    void createRestaurant_shouldReturnCreated() throws Exception {
        when(restaurantService.createRestaurant(any(CreateRestaurantRequest.class)))
                .thenReturn(restaurantDto);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(RESTAURANT_ID.toString()))
                .andExpect(jsonPath("$.name").value(RESTAURANT_NAME));
    }

    @Test
    void createRestaurant_shouldReturn400_whenNameBlank() throws Exception {
        createRequest.setName("");
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRestaurant_shouldReturn400_whenCityIdNull() throws Exception {
        createRequest.setCityId(null);
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateRestaurant_shouldReturnUpdated() throws Exception {
        when(restaurantService.updateRestaurant(eq(RESTAURANT_ID), any(UpdateRestaurantRequest.class)))
                .thenReturn(restaurantDto);

        mockMvc.perform(put(BASE_URL + "/{id}", RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(RESTAURANT_ID.toString()));
    }

    @Test
    void updateRestaurant_shouldReturn404_whenNotFound() throws Exception {
        when(restaurantService.updateRestaurant(eq(RESTAURANT_ID), any(UpdateRestaurantRequest.class)))
                .thenThrow(restaurantNotFound(RESTAURANT_ID));

        mockMvc.perform(put(BASE_URL + "/{id}", RESTAURANT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteRestaurant_shouldReturnNoContent() throws Exception {
        doNothing().when(restaurantService).deleteRestaurant(RESTAURANT_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", RESTAURANT_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteRestaurant_shouldReturn404_whenNotFound() throws Exception {
        doThrow(restaurantNotFound(RESTAURANT_ID))
                .when(restaurantService).deleteRestaurant(RESTAURANT_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", RESTAURANT_ID))
                .andExpect(status().isNotFound());
    }
}
