package ru.vtvhw.spring.restauranthub.repository.jdbc;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import ru.vtvhw.spring.restauranthub.dto.RestaurantDto;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RestaurantJdbcRepository {
    private final JdbcTemplate jdbcTemplate;

    public List<RestaurantDto> findRestaurantsByCityOrderByRatingDesc(UUID cityId) {
        var sql = """
                SELECT r.id AS restaurant_id, r.name AS restaurant_name,
                       c.id AS city_id, c.name AS city_name,
                       r.average_rating
                FROM restaurants r
                JOIN cities c ON r.city_id = c.id
                WHERE c.id = ?
                ORDER BY r.average_rating DESC
                """;
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                RestaurantDto.builder()
                        .id(UUID.fromString(rs.getString("restaurant_id")))
                        .name(rs.getString("restaurant_name"))
                        .cityId(UUID.fromString(rs.getString("city_id")))
                        .cityName(rs.getString("city_name"))
                        .averageRating(rs.getBigDecimal("average_rating"))
                        .build()
                , cityId.toString());
    }
}
