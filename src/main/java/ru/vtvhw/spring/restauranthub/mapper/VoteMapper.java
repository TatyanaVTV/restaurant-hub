package ru.vtvhw.spring.restauranthub.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.vtvhw.spring.restauranthub.dto.VoteDto;
import ru.vtvhw.spring.restauranthub.entity.Vote;

@Mapper(componentModel = "spring")
public interface VoteMapper {

    @Mapping(source = "restaurant.id", target = "restaurantId")
    @Mapping(source = "restaurant.name", target = "restaurantName")
    VoteDto toDto(Vote vote);

    @Mapping(target = "restaurant", ignore = true)
    Vote toEntity(VoteDto dto);
}
