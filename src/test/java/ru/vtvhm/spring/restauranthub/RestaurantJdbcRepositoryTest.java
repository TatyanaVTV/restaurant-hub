package ru.vtvhm.spring.restauranthub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import ru.vtvhw.spring.restauranthub.RestaurantApplication;
import ru.vtvhw.spring.restauranthub.entity.City;
import ru.vtvhw.spring.restauranthub.entity.Restaurant;
import ru.vtvhw.spring.restauranthub.repository.jdbc.RestaurantJdbcRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.CityRepository;
import ru.vtvhw.spring.restauranthub.repository.jpa.RestaurantRepository;

import java.math.BigDecimal;
import java.util.UUID;

import static java.math.RoundingMode.HALF_UP;
import static org.assertj.core.api.Assertions.assertThat;

@ContextConfiguration(classes = RestaurantApplication.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(RestaurantJdbcRepository.class)
public class RestaurantJdbcRepositoryTest {

    @Autowired
    private RestaurantJdbcRepository repository;

    @Autowired
    private CityRepository cityRepository;

    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String RESTAURANT_A = "Restaurant A";
    private static final String RESTAURANT_B = "Restaurant B";
    private static final String RESTAURANT_C = "Restaurant C";
    private static final String RESTAURANT_D = "Restaurant D";

    private static final String CITY_MOSCOW = "Moscow";
    private static final String CITY_SPB = "SPB";
    private static final String CITY_KAZAN = "Kazan";

    private City city1;
    private City city2;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM restaurants");
        jdbcTemplate.execute("DELETE FROM cities");

        city1 = createCity(CITY_MOSCOW);
        city2 = createCity(CITY_SPB);

        var restaurantA = Restaurant.builder()
                .name(RESTAURANT_A)
                .city(city1)
                .averageRating(BigDecimal.valueOf(4.5))
                .build();
        var restaurantB = Restaurant.builder()
                .name(RESTAURANT_B)
                .city(city1)
                .averageRating(BigDecimal.valueOf(3.8))
                .build();
        var restaurantC = Restaurant.builder()
                .name(RESTAURANT_C)
                .city(city1)
                .averageRating(BigDecimal.valueOf(4.9))
                .build();
        var restaurantD = Restaurant.builder()
                .name(RESTAURANT_D)
                .city(city2)
                .averageRating(BigDecimal.valueOf(2.0))
                .build();

        restaurantRepository.saveAll(java.util.List.of(restaurantA, restaurantB, restaurantC, restaurantD));
        restaurantRepository.flush();
    }

    @Test
    void findRestaurantsByCityOrderByRatingDesc_shouldReturnSortedForCityWithRestaurants() {
        var result = repository.findRestaurantsByCityOrderByRatingDesc(city1.getId());

        assertThat(result).hasSize(3);
        assertThat(result)
                .extracting("name")
                .containsExactly(RESTAURANT_C, RESTAURANT_A, RESTAURANT_B);
        assertThat(result)
                .extracting("averageRating")
                .containsExactly(
                        BigDecimal.valueOf(4.9).setScale(2, HALF_UP),
                        BigDecimal.valueOf(4.5).setScale(2, HALF_UP),
                        BigDecimal.valueOf(3.8).setScale(2, HALF_UP)
                );

        result.forEach(dto -> {
            assertThat(dto.getCityId()).isEqualTo(city1.getId());
            assertThat(dto.getCityName()).isEqualTo(CITY_MOSCOW);
        });
    }

    @Test
    void findRestaurantsByCityOrderByRatingDesc_shouldReturnEmptyForCityWithoutRestaurants() {
        var emptyCity = createCity(CITY_KAZAN);
        var result = repository.findRestaurantsByCityOrderByRatingDesc(emptyCity.getId());
        assertThat(result).isEmpty();
    }

    @Test
    void findRestaurantsByCityOrderByRatingDesc_shouldReturnEmptyForNonExistentCityId() {
        var result = repository.findRestaurantsByCityOrderByRatingDesc(UUID.randomUUID());
        assertThat(result).isEmpty();
    }

    private City createCity(String name) {
        return cityRepository.save(new City(name));
    }
}
