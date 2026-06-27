package ru.vtvhw.spring.restauranthub.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.vtvhw.spring.restauranthub.dto.CityDto;
import ru.vtvhw.spring.restauranthub.entity.City;

@Mapper(componentModel = "spring")
public interface CityMapper {

    CityDto toDto(City city);

    @Mapping(target = "restaurants", ignore = true)
    City toEntity(CityDto dto);
}
