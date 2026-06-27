package ru.vtvhw.spring.restauranthub.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateCityRequest {
    @NotBlank
    private String name;
}
