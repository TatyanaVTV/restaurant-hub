package ru.vtvhm.spring.restauranthub.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.vtvhw.spring.restauranthub.dto.CityDto;
import ru.vtvhw.spring.restauranthub.dto.CreateCityRequest;
import ru.vtvhw.spring.restauranthub.entity.City;
import ru.vtvhw.spring.restauranthub.exception.ResourceNotFoundException;
import ru.vtvhw.spring.restauranthub.mapper.CityMapper;
import ru.vtvhw.spring.restauranthub.repository.jpa.CityRepository;
import ru.vtvhw.spring.restauranthub.service.impl.CityServiceImpl;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static java.lang.String.format;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CityServiceTest {

    @Mock
    private CityRepository cityRepository;

    @Mock
    private CityMapper cityMapper;

    @InjectMocks
    private CityServiceImpl cityService;

    private static final String NEW_NAME = "New";
    private static final String OLD_NAME = "Old";
    private static final City MSK = City.builder().id(UUID.randomUUID()).name("Moscow").build();

    @Test
    void getAllCities_shouldReturnListOfDtos() {
        var dto = new CityDto();
        dto.setId(MSK.getId());
        dto.setName(MSK.getName());

        when(cityRepository.findAll()).thenReturn(List.of(MSK));
        when(cityMapper.toDto(MSK)).thenReturn(dto);

        var result = cityService.getAllCities();

        assertThat(result).hasSize(1).containsExactly(dto);
        verify(cityRepository).findAll();
        verify(cityMapper).toDto(MSK);
    }

    @Test
    void getCityById_shouldReturnDto_whenExists() {
        var dto = new CityDto();
        dto.setId(MSK.getId());
        dto.setName(MSK.getName());

        when(cityRepository.findById(MSK.getId())).thenReturn(Optional.of(MSK));
        when(cityMapper.toDto(MSK)).thenReturn(dto);

        var result = cityService.getCityById(MSK.getId());

        assertThat(result).isEqualTo(dto);
    }

    @Test
    void getCityById_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        when(cityRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cityService.getCityById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Город с ID = %s не найден", id));
    }

    @Test
    void createCity_shouldSaveAndReturnDto() {
        var request = new CreateCityRequest();
        request.setName(MSK.getName());

        var dto = new CityDto();
        dto.setId(MSK.getId());
        dto.setName(MSK.getName());

        when(cityRepository.save(any(City.class))).thenReturn(MSK);
        when(cityMapper.toDto(MSK)).thenReturn(dto);

        var result = cityService.createCity(request);

        assertThat(result).isEqualTo(dto);
        verify(cityRepository).save(any(City.class));
    }

    @Test
    void updateCity_shouldUpdateAndReturnDto_whenExists() {
        var id = UUID.randomUUID();
        var existing = City.builder().id(id).name(OLD_NAME).build();

        var request = new CreateCityRequest();
        request.setName(NEW_NAME);

        var updated = City.builder().id(id).name(NEW_NAME).build();

        var dto = new CityDto();
        dto.setId(id);
        dto.setName(NEW_NAME);

        when(cityRepository.findById(id)).thenReturn(Optional.of(existing));
        when(cityRepository.save(existing)).thenReturn(updated);
        when(cityMapper.toDto(updated)).thenReturn(dto);

        var result = cityService.updateCity(id, request);

        assertThat(result).isEqualTo(dto);
        assertThat(existing.getName()).isEqualTo(NEW_NAME);
        verify(cityRepository).save(existing);
    }

    @Test
    void updateCity_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        var request = new CreateCityRequest();
        request.setName(MSK.getName());

        when(cityRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cityService.updateCity(id, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Город с ID = %s не найден", id));
    }

    @Test
    void deleteCity_shouldDelete_whenExists() {
        var id = UUID.randomUUID();
        when(cityRepository.existsById(id)).thenReturn(true);

        cityService.deleteCity(id);

        verify(cityRepository).deleteById(id);
    }

    @Test
    void deleteCity_shouldThrowNotFound_whenMissing() {
        var id = UUID.randomUUID();
        when(cityRepository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> cityService.deleteCity(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(format("Город с ID = %s не найден", id));
    }
}
