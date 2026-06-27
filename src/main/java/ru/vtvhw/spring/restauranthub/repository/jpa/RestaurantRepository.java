package ru.vtvhw.spring.restauranthub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vtvhw.spring.restauranthub.entity.Restaurant;

import java.util.UUID;

public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {
}
