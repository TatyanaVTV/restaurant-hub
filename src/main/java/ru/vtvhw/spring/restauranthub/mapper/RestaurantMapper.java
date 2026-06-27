package ru.vtvhw.spring.restauranthub.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;
import ru.vtvhw.spring.restauranthub.entity.Restaurant;

@Mapper(componentModel = "spring")
public interface RestaurantMapper {

    @Mapping(source = "city.id", target = "cityId")
    @Mapping(source = "city.name", target = "cityName")
    RestaurantDto toDto(Restaurant restaurant);

    @Mapping(target = "city", ignore = true)
    @Mapping(target = "votes", ignore = true)
    Restaurant toEntity(RestaurantDto dto);
}
