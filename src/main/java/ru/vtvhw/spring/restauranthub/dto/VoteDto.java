package ru.vtvhw.spring.restauranthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoteDto {
    private UUID id;
    private BigDecimal rating;
    private String comment;
    private UUID restaurantId;
    private String restaurantName;
}