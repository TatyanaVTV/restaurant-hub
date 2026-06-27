package ru.vtvhw.spring.restauranthub.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class RestaurantDto {
    private UUID id;
    private String name;
    private UUID cityId;
    private String cityName;
    private BigDecimal averageRating;
}
