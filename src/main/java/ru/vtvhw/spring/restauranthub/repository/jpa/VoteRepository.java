package ru.vtvhw.spring.restauranthub.repository.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.vtvhw.spring.restauranthub.entity.Vote;

import java.util.UUID;

public interface VoteRepository extends JpaRepository<Vote, UUID> {
}
