package ru.vtvhw.spring.restauranthub.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class CreateRestaurantRequest {
    @NotBlank
    private String name;
    @NotNull
    private UUID cityId;
}
