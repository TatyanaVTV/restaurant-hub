package ru.vtvhw.spring.restauranthub.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static jakarta.persistence.CascadeType.ALL;
import static jakarta.persistence.FetchType.LAZY;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.HALF_UP;

@Entity
@Table(name = "restaurants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "city_id", nullable = false)
    private City city;

    @Builder.Default
    @Column(name = "average_rating", precision = 3, scale = 2)
    private BigDecimal averageRating = ZERO;

    @Builder.Default
    @OneToMany(mappedBy = "restaurant", cascade = ALL, orphanRemoval = true)
    private List<Vote> votes = new ArrayList<>();

    public Restaurant(String name, City city) {
        this.name = name;
        this.city = city;
    }

    public void addVote(Vote vote) {
        votes.add(vote);
        vote.setRestaurant(this);
        recalculateAverageRating();
    }

    public void recalculateAverageRating() {
        if (votes.isEmpty()) {
            averageRating = ZERO;
            return;
        }
        var sum = votes.stream()
                .map(Vote::getRating)
                .reduce(ZERO, BigDecimal::add);
        var count = BigDecimal.valueOf(votes.size());
        averageRating = sum.divide(count, 2, HALF_UP);
    }
}
