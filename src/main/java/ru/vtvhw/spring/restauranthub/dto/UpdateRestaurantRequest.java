package ru.vtvhw.spring.restauranthub.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.UUID;

@Data
public class UpdateRestaurantRequest {
    @NotBlank
    private String name;
    private UUID cityId;
}
