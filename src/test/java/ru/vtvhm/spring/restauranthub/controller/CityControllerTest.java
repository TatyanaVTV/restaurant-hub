package ru.vtvhm.spring.restauranthub.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.vtvhw.spring.restauranthub.RestaurantApplication;
import ru.vtvhw.spring.restauranthub.controller.CityController;
import ru.vtvhw.spring.restauranthub.dto.CityDto;
import ru.vtvhw.spring.restauranthub.dto.CreateCityRequest;
import ru.vtvhw.spring.restauranthub.service.CityService;

import java.util.List;
import java.util.UUID;

import static java.lang.String.format;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException.cityNotFound;

@ContextConfiguration(classes = RestaurantApplication.class)
@WebMvcTest(CityController.class)
public class CityControllerTest {
    private static final String BASE_URL = "/api/v1/cities";
    private static final UUID CITY_ID = UUID.randomUUID();
    private static final String CITY_NAME = "Moscow";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CityService cityService;

    private CityDto cityDto;
    private CreateCityRequest createRequest;

    @BeforeEach
    void setUp() {
        cityDto = new CityDto();
        cityDto.setId(CITY_ID);
        cityDto.setName(CITY_NAME);

        createRequest = new CreateCityRequest();
        createRequest.setName(CITY_NAME);
    }

    @Test
    void getAllCities_shouldReturnList() throws Exception {
        when(cityService.getAllCities()).thenReturn(List.of(cityDto));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(CITY_ID.toString()))
                .andExpect(jsonPath("$[0].name").value(CITY_NAME));
    }

    @Test
    void getCityById_shouldReturnCity_whenExists() throws Exception {
        when(cityService.getCityById(CITY_ID)).thenReturn(cityDto);

        mockMvc.perform(get(BASE_URL + "/{id}", CITY_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CITY_ID.toString()))
                .andExpect(jsonPath("$.name").value(CITY_NAME));
    }

    @Test
    void getCityById_shouldReturn404_whenNotFound() throws Exception {
        when(cityService.getCityById(CITY_ID)).thenThrow(cityNotFound(CITY_ID));

        mockMvc.perform(get(BASE_URL + "/{id}", CITY_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(format("Город с ID = %s не найден", CITY_ID)));
    }

    @Test
    void createCity_shouldReturnCreated() throws Exception {
        when(cityService.createCity(any(CreateCityRequest.class))).thenReturn(cityDto);

        mockMvc.perform(post(BASE_URL)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(CITY_ID.toString()))
                .andExpect(jsonPath("$.name").value(CITY_NAME));
    }

    @Test
    void createCity_shouldReturn400_whenNameIsBlank() throws Exception {
        createRequest.setName("");
        mockMvc.perform(post(BASE_URL)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateCity_shouldReturnUpdated() throws Exception {
        when(cityService.updateCity(eq(CITY_ID), any(CreateCityRequest.class))).thenReturn(cityDto);

        mockMvc.perform(put(BASE_URL + "/{id}", CITY_ID)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(CITY_ID.toString()))
                .andExpect(jsonPath("$.name").value(CITY_NAME));
    }

    @Test
    void updateCity_shouldReturn404_whenNotFound() throws Exception {
        when(cityService.updateCity(eq(CITY_ID), any(CreateCityRequest.class)))
                .thenThrow(cityNotFound(CITY_ID));

        mockMvc.perform(put(BASE_URL + "/{id}", CITY_ID)
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteCity_shouldReturnNoContent() throws Exception {
        doNothing().when(cityService).deleteCity(CITY_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", CITY_ID))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteCity_shouldReturn404_whenNotFound() throws Exception {
        doThrow(cityNotFound(CITY_ID)).when(cityService).deleteCity(CITY_ID);

        mockMvc.perform(delete(BASE_URL + "/{id}", CITY_ID))
                .andExpect(status().isNotFound());
    }
}
