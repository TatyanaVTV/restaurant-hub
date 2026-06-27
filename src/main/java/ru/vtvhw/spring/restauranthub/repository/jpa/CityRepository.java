package ru.vtvhw.spring.restauranthub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vtvhw.spring.restauranthub.entity.City;

import java.util.UUID;

public interface CityRepository extends JpaRepository<City, UUID> {
}
